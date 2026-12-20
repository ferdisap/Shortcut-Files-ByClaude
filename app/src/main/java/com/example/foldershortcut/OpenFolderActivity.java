package com.example.foldershortcut;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.Toast;

public class OpenFolderActivity extends Activity {
    private static final String[] PACKAGES = {
            "com.google.android.documentsui",
            "com.android.documentsui",
            "com.google.android.apps.nbu.files"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Uri folder = getIntent().getData();
        if (folder != null) {
            open(folder);
        }
        finish();
    }

    private boolean tryStart(Intent i) {
        try {
            startActivity(i);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    private Intent view(Uri folder, String mime, String pkg) {
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(folder, mime);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        if (pkg != null) {
            i.setPackage(pkg);
        }
        return i;
    }

    private void open(Uri folder) {
        String dir = DocumentsContract.Document.MIME_TYPE_DIR;

        // 1. Aplikasi file manager sistem / Files by Google
        for (String pkg : PACKAGES) {
            if (tryStart(view(folder, dir, pkg))) return;
        }
        // 2. Aplikasi default apa pun yang mendukung buka folder
        if (tryStart(view(folder, dir, null))) return;
        if (tryStart(view(folder, "resource/folder", null))) return;

        // 3. Cadangan: pemilih folder yang langsung terbuka di folder tujuan
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        pick.putExtra(DocumentsContract.EXTRA_INITIAL_URI, folder);
        pick.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (tryStart(pick)) return;

        Toast.makeText(this, "Tidak ada aplikasi yang bisa membuka folder ini", Toast.LENGTH_LONG).show();
    }
}
