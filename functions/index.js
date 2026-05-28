const functions = require('firebase-functions');
const admin = require('firebase-admin');

admin.initializeApp();

const db = admin.firestore();

exports.procesarResultados = functions.pubsub.schedule('every 60 minutes')
    .timeZone('America/Bogota')
    .onRun(async (context) => {
        const cacheDoc = await db.collection('cache_partidos').doc('resultados').get();
        if (!cacheDoc.exists) {
            console.log('No hay cache de resultados');
            return;
        }

        const jsonData = cacheDoc.data()?.data;
        if (!jsonData) {
            console.log('Cache vacío');
            return;
        }

        const partidos = JSON.parse(jsonData);
        const conScore = partidos.filter(p => p.intHomeScore != null && p.intAwayScore != null);

        if (conScore.length === 0) {
            console.log('No hay partidos con resultado');
            return;
        }

        const procSnap = await db.collection('resultados_procesados').get();
        const procesados = new Set(procSnap.docs.map(d => d.id));

        const pendientes = conScore.filter(p => !procesados.has(p.idEvent));
        if (pendientes.length === 0) {
            console.log('Todos los partidos ya fueron procesados');
            return;
        }

        console.log(`Procesando ${pendientes.length} partido(s) nuevo(s)...`);

        for (const p of pendientes) {
            const gLocal = parseInt(p.intHomeScore);
            const gVisit = parseInt(p.intAwayScore);
            const resultado = gLocal > gVisit ? 'local' : gLocal === gVisit ? 'empate' : 'visitante';

            const votosSnap = await db
                .collection('votos')
                .where('idEvent', '==', p.idEvent)
                .get();

            const totalVotos = votosSnap.size;
            let aciertos = 0;

            if (totalVotos > 0) {
                const batch = db.batch();

                for (const docVoto of votosSnap.docs) {
                    const data = docVoto.data();
                    const esCorrecta = data.prediccion === resultado;
                    batch.update(docVoto.ref, { esCorrecta });

                    if (esCorrecta) {
                        aciertos++;
                        const userId = data.userId;
                        const rankingRef = db.collection('ranking').doc(userId);
                        const rankDoc = await rankingRef.get();

                        if (rankDoc.exists) {
                            batch.update(rankingRef, {
                                puntosTotal: admin.firestore.FieldValue.increment(3),
                                aciertosTotal: admin.firestore.FieldValue.increment(1),
                                ultimaActualizacion: admin.firestore.FieldValue.serverTimestamp(),
                            });
                        } else {
                            const userDoc = await db.collection('users').doc(userId).get();
                            batch.set(rankingRef, {
                                userId,
                                nombre: userDoc.data()?.nombre || 'Jugador',
                                fotoUrl: userDoc.data()?.fotoUrl || '',
                                puntosTotal: 3,
                                aciertosTotal: 1,
                                ultimaActualizacion: admin.firestore.FieldValue.serverTimestamp(),
                            });
                        }
                    }
                }

                await batch.commit();
            }

            await db.collection('resultados_procesados').doc(p.idEvent).set({
                procesado: true,
                timestamp: admin.firestore.FieldValue.serverTimestamp(),
                resultado,
                local: p.strHomeTeam,
                visitante: p.strAwayTeam,
                golesLocal: gLocal,
                golesVisitante: gVisit,
                totalVotos,
                aciertos,
            });

            console.log(`Partido ${p.idEvent}: ${aciertos}/${totalVotos} aciertos`);
        }

        console.log('Auto-cálculo completado');
    });
