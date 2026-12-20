package com.example.foldershortcut;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ_PICK_FOLDER = 1;

    private EditText nameInput;
    private TextView status;
    private Uri treeUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        Button pick = new Button(this);
        pick.setText("1. Pilih folder");
        pick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                startActivityForResult(i, REQ_PICK_FOLDER);
            }
        });

        status = new TextView(this);
        status.setText("Belum ada folder dipilih");
        status.setPadding(0, pad / 2, 0, pad / 2);

        nameInput = new EditText(this);
        nameInput.setHint("Nama shortcut");
        nameInput.setSingleLine(true);

        Button create = new Button(this);
        create.setText("2. Tambahkan ke layar utama");
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createShortcut();
            }
        });

        root.addView(pick);
        root.addView(status);
        root.addView(nameInput);
        root.addView(create);
        setContentView(root);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_FOLDER && resultCode == RESULT_OK && data != null) {
            treeUri = data.getData();
            String docId = DocumentsContract.getTreeDocumentId(treeUri);
            String name = docId;
            int cut = Math.max(name.lastIndexOf('/'), name.lastIndexOf(':'));
            if (cut >= 0 && cut < name.length() - 1) {
                name = name.substring(cut + 1);
            }
            if (name.isEmpty()) {
                name = "Folder";
            }
            status.setText("Folder: " + docId);
            nameInput.setText(name);
        }
    }

    private void createShortcut() {
        if (treeUri == null) {
            Toast.makeText(this, "Pilih folder dulu", Toast.LENGTH_SHORT).show();
            return;
        }
        ShortcutManager sm = getSystemService(ShortcutManager.class);
        if (sm == null || !sm.isRequestPinShortcutSupported()) {
            Toast.makeText(this, "Launcher tidak mendukung pin shortcut", Toast.LENGTH_LONG).show();
            return;
        }

        String docId = DocumentsContract.getTreeDocumentId(treeUri);
        Uri folderUri = DocumentsContract.buildDocumentUri(treeUri.getAuthority(), docId);

        Intent open = new Intent(Intent.ACTION_VIEW);
        open.setDataAndType(folderUri, DocumentsContract.Document.MIME_TYPE_DIR);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);

        String label = nameInput.getText().toString().trim();
        if (label.isEmpty()) {
            label = "Folder";
        }

        ShortcutInfo info = new ShortcutInfo.Builder(this, "folder_" + Math.abs(docId.hashCode()))
                .setShortLabel(label)
                .setLongLabel(label)
                .setIcon(Icon.createWithResource(this, R.drawable.ic_folder))
                .setIntent(open)
                .build();

        sm.requestPinShortcut(info, null);
    }
}
