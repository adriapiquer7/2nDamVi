package com.example.agenda;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public class Utils {

    /** Abre el marcador con el número (no necesita permisos). */
    public static void call(Context ctx, String phone) {
        if (phone == null || phone.trim().isEmpty()) return;
        start(ctx, new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim())));
    }

    /** Abre la app de correo con el destinatario relleno. */
    public static void mail(Context ctx, String email) {
        if (email == null || email.trim().isEmpty()) return;
        start(ctx, new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email.trim())));
    }

    private static void start(Context ctx, Intent i) {
        try {
            ctx.startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
