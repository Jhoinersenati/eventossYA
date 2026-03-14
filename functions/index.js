const functions = require('firebase-functions');
const admin = require('firebase-admin');
const { JWT } = require('google-auth-library');

admin.initializeApp();

const key = require('./service-account-wallet.json');

// IDs reales de la consola (idealmente usar variables de entorno)
const ISSUER_ID = process.env.ISSUER_ID || '3388000000023083914'; 
const CLASS_ID = process.env.CLASS_ID || 'clase1'; 

/**
 * Genera una URL para guardar un ticket en Google Wallet.
 */
exports.getWalletSaveUrl = functions.https.onCall(async (data, context) => {
    if (!context.auth) {
        throw new functions.https.HttpsError('unauthenticated', 'Debe iniciar sesión.');
    }

    const { ticketId } = data;
    if (!ticketId) {
        throw new functions.https.HttpsError('invalid-argument', 'ID de ticket requerido.');
    }

    try {
        const ticketDoc = await admin.firestore().collection('tickets').doc(ticketId).get();
        if (!ticketDoc.exists) {
            throw new functions.https.HttpsError('not-found', 'El ticket no existe.');
        }

        const ticketData = ticketDoc.data();

        const genericObject = {
            id: `${ISSUER_ID}.${ticketId}`,
            classId: `${ISSUER_ID}.${CLASS_ID}`,
            genericType: 'GENERIC_EVENT_TICKET',
            cardTitle: { defaultValue: { language: 'es', value: 'eventossYA' } },
            header: { defaultValue: { language: 'es', value: ticketData.eventTitle || 'Mi Ticket' } },
            subheader: { defaultValue: { language: 'es', value: 'Asistente' } },
            barcode: { type: 'QR_CODE', value: ticketData.code },
            hexBackgroundColor: '#4285f4'
        };

        const jwtClient = new JWT(
            key.client_email,
            null,
            key.private_key,
            ['https://www.googleapis.com/auth/wallet_object.issuer']
        );

        const token = await jwtClient.signPayload({
            iss: key.client_email,
            aud: 'google',
            typ: 'savetowallet',
            payload: {
                genericObjects: [genericObject]
            }
        });

        return { saveUrl: `https://pay.google.com/gp/v/save/${token}` };

    } catch (error) {
        console.error('ERROR WALLET:', error);
        throw new functions.https.HttpsError('internal', error.message);
    }
});

/**
 * Escanea un ticket y lo valida en Firestore.
 */
exports.scanTicket = functions.https.onCall(async (data, context) => {
    // 1. Validar autenticación y rol (Solo admin o staff)
    if (!context.auth) {
        throw new functions.https.HttpsError('unauthenticated', 'Debe iniciar sesión.');
    }

    const uid = context.auth.uid;
    const userDoc = await admin.firestore().collection('users').doc(uid).get();
    const role = userDoc.data()?.role?.toLowerCase();

    if (role !== 'admin' && role !== 'administrador' && role !== 'staff') {
        throw new functions.https.HttpsError('permission-denied', 'No tienes permiso para escanear tickets.');
    }

    const { code } = data;
    if (!code) {
        throw new functions.https.HttpsError('invalid-argument', 'Código de ticket no proporcionado.');
    }

    try {
        // 2. Buscar ticket por su código único
        const ticketQuery = await admin.firestore().collection('tickets')
            .where('code', '==', code)
            .limit(1)
            .get();

        if (ticketQuery.empty) {
            throw new functions.https.HttpsError('not-found', 'Ticket inválido o no encontrado.');
        }

        const ticketDoc = ticketQuery.docs[0];
        const ticketData = ticketDoc.data();

        // 3. Verificar si ya fue usado
        if (ticketData.status === 'USED') {
            return { message: `ERROR: El ticket para "${ticketData.eventTitle}" ya fue utilizado.` };
        }

        // 4. Marcar como usado
        await ticketDoc.ref.update({
            status: 'USED',
            scannedAt: admin.firestore.FieldValue.serverTimestamp(),
            scannedBy: uid
        });

        return { message: `ÉXITO: Entrada válida para "${ticketData.eventTitle}". ¡Bienvenido!` };

    } catch (error) {
        console.error('ERROR SCANNER:', error);
        throw new functions.https.HttpsError('internal', error.message);
    }
});
