package com.citygo.publish;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.getcapacitor.BridgeActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends BridgeActivity {
    private File currentShareFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WebView webView = getBridge().getWebView();
        webView.addJavascriptInterface(new NativeShareBridge(), "NativeShare");
    }

    public class NativeShareBridge {
        @JavascriptInterface
        public void copyText(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("CITY GO PUBLISH", text));
                }
            });
        }

        @JavascriptInterface
        public void openUrl(String url, String text) {
            runOnUiThread(() -> {
                try {
                    if (text != null && !text.isEmpty()) {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("CITY GO PUBLISH", text));
                    }
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذر فتح الرابط — تأكد من صحة رابط الصفحة", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public boolean startFile(String fileName) {
            try {
                File dir = new File(getCacheDir(), "shares");
                if (!dir.exists()) dir.mkdirs();
                String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
                currentShareFile = new File(dir, safeName);
                if (currentShareFile.exists()) currentShareFile.delete();
                return currentShareFile.createNewFile();
            } catch (IOException e) {
                currentShareFile = null;
                return false;
            }
        }

        @JavascriptInterface
        public boolean appendChunk(String base64Chunk) {
            if (currentShareFile == null) return false;
            try (FileOutputStream fos = new FileOutputStream(currentShareFile, true)) {
                fos.write(Base64.decode(base64Chunk, Base64.DEFAULT));
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void share(String mimeType, String text, String pkgName, String fallbackPkg, boolean hasFile) {
            runOnUiThread(() -> {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null && text != null && !text.isEmpty()) {
                        cm.setPrimaryClip(ClipData.newPlainText("CITY GO PUBLISH", text));
                    }

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType((mimeType != null && !mimeType.isEmpty()) ? mimeType : (hasFile ? "*/*" : "text/plain"));
                    if (text != null && !text.isEmpty()) intent.putExtra(Intent.EXTRA_TEXT, text);

                    if (hasFile && currentShareFile != null && currentShareFile.exists()) {
                        Uri uri = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".fileprovider", currentShareFile);
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    }

                    PackageManager pm = getPackageManager();
                    String target = null;
                    if (pkgName != null && !pkgName.isEmpty() && isInstalled(pm, pkgName)) target = pkgName;
                    else if (fallbackPkg != null && !fallbackPkg.isEmpty() && isInstalled(pm, fallbackPkg)) target = fallbackPkg;

                    if (target != null) {
                        intent.setPackage(target);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } else {
                        Intent chooser = Intent.createChooser(intent, "مشاركة عبر...");
                        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(chooser);
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذر فتح التطبيق مباشرة", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private boolean isInstalled(PackageManager pm, String pkg) {
            try { pm.getPackageInfo(pkg, 0); return true; }
            catch (PackageManager.NameNotFoundException e) { return false; }
        }
    }
}
