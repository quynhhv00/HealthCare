const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

const ALERT_THROTTLE_MINUTES = 15;

// helper: check last alert time to avoid spam
async function canSendAlert(deviceId) {
  const snap = await admin.database().ref(`/alerts_meta/${deviceId}`).once('value');
  const meta = snap.val();
  if (!meta || !meta.lastSent) return true;
  const last = new Date(meta.lastSent);
  const diff = (Date.now() - last.getTime()) / (1000*60);
  return diff >= ALERT_THROTTLE_MINUTES;
}

async function updateLastAlert(deviceId) {
  await admin.database().ref(`/alerts_meta/${deviceId}`).set({
    lastSent: new Date().toISOString()
  });
}

exports.monitorHealthData = functions.database
  .ref('/sensor_data/{deviceId}/{recordId}')
  .onCreate(async (snapshot, context) => {
    try {
      const data = snapshot.val();
      const deviceId = context.params.deviceId;
      if (!data) return null;

      const heartRate = Number(data.heart_rate);
      const spo2 = Number(data.SpO2);
      let alertMessage = null;

      // rules (tùy chỉnh nếu cần)
      if (!isNaN(heartRate)) {
        if (heartRate > 120) alertMessage = `Nhịp tim quá cao: ${heartRate} bpm`;
        else if (heartRate < 50) alertMessage = `Nhịp tim quá thấp: ${heartRate} bpm`;
      }
      if (!alertMessage && !isNaN(spo2) && spo2 < 90) {
        alertMessage = `SpO₂ thấp: ${spo2}%`;
      }

      if (!alertMessage) return null;

      if (!(await canSendAlert(deviceId))) {
        console.log(`Throttled alert for ${deviceId}`);
        return null;
      }

      const timestamp = new Date().toISOString();

      // Lưu alert vào /alerts/{deviceId}
      await admin.database().ref(`/alerts/${deviceId}`).set({
        message: alertMessage,
        timestamp: timestamp
      });

      // update meta (throttle)
      await updateLastAlert(deviceId);

      // Lấy fcm token
      const tokenSnap = await admin.database().ref(`/users/${deviceId}/fcmToken`).once('value');
      const token = tokenSnap.val();

      if (!token) {
        console.log(`No fcmToken for ${deviceId}`);
        return null;
      }

      const payload = {
        notification: {
          title: "Cảnh báo sức khỏe 🚨",
          body: alertMessage
        },
        data: {
          deviceId,
          timestamp,
          type: "health_alert"
        }
      };

      const response = await admin.messaging().sendToDevice(token, payload);
      console.log('FCM response:', response);
      return null;
    } catch (err) {
      console.error("monitorHealthData error:", err);
      return null;
    }
  });
