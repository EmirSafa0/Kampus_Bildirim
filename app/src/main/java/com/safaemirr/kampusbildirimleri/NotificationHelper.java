package com.safaemirr.kampusbildirimleri;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class NotificationHelper {

    // Bildirimler için kullandığımız kanal kimliğini tanımlıyoruz
    private static final String CHANNEL_ID = "report_updates";

    // Sistem bildirimi göndermek için kullandığımız yardımcı metot
    public static void send(Context context, String title, String message) {

        // NotificationManager servisinden bildirim yöneticisini alıyoruz
        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Android O ve üzeri sürümler için bildirim kanalını oluşturuyoruz
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Bildirim Güncellemeleri",
                            NotificationManager.IMPORTANCE_HIGH
                    );
            nm.createNotificationChannel(channel);
        }

        // Bildirim içeriğini ve özelliklerini ayarlıyoruz
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        // Bildirimi sistem üzerinden gönderiyoruz
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }
}
