package com.example.emsismartpresence;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class PDFHelper {
    public static void openPdfFromRaw(Context context, int resId, String filename) {
        try {
            File outFile = new File(context.getCacheDir(), filename);
            InputStream inputStream = context.getResources().openRawResource(resId);
            FileOutputStream outputStream = new FileOutputStream(outFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", outFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Erreur d'ouverture du PDF", Toast.LENGTH_SHORT).show();
        }
    }
}
