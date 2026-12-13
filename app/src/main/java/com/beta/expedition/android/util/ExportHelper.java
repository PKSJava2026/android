package com.beta.expedition.android.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class ExportHelper {

    private ExportHelper() {
    }

    public static void shareFile(Context context, String fileName, String mimeType, byte[] data) {
        try {
            File dir = new File(context.getCacheDir(), "exports");
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("Cannot create exports dir");
            }
            File file = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(data);
            }
            Uri uri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".fileprovider",
                    file
            );
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(mimeType);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(intent, "Экспорт: " + fileName));
        } catch (Exception e) {
            Toast.makeText(context, "Ошибка экспорта: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
