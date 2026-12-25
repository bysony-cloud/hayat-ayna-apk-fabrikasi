package com.hayatayna.hayataynav64apk;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import android.media.MediaScannerConnection;
import com.getcapacitor.BridgeActivity;
import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends BridgeActivity {
  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    final WebView wv = this.bridge.getWebView();
    wv.getSettings().setAllowFileAccess(true);
    wv.addJavascriptInterface(new Object() {
      @JavascriptInterface
      public void saveBase64(String b64Data, String fileName) {
        try {
          int idx = b64Data.indexOf(",");
          String clean = idx >= 0 ? b64Data.substring(idx + 1) : b64Data;
          byte[] bytes = Base64.decode(clean, Base64.DEFAULT);
          String safeName = (fileName == null || fileName.trim().isEmpty()) ? "HayatAyna_Dosya.html" : fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
          File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
          if (!dir.exists()) dir.mkdirs();
          File out = new File(dir, safeName);
          FileOutputStream fos = new FileOutputStream(out);
          fos.write(bytes);
          fos.flush();
          fos.close();
          MediaScannerConnection.scanFile(MainActivity.this, new String[]{out.getAbsolutePath()}, null, null);
          runOnUiThread(() -> Toast.makeText(MainActivity.this, "Download klasorune kaydedildi: " + safeName, Toast.LENGTH_LONG).show());
        } catch (Exception e) {
          runOnUiThread(() -> Toast.makeText(MainActivity.this, "Kayit hatasi: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
      }
    }, "HayatAynaBridge");
    wv.setDownloadListener(new DownloadListener() {
      @Override
      public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
        String fname = "HayatAyna_Cikti.html";
        if (contentDisposition != null && contentDisposition.contains("filename=")) {
          fname = contentDisposition.split("filename=")[1].replace("\"", "").trim();
        }
        final String finalName = fname;
        String js = "(function(){try{fetch('" + url + "').then(r=>r.blob()).then(b=>{var rd=new FileReader();rd.onloadend=function(){window.HayatAynaBridge.saveBase64(rd.result,'" + finalName + "');};rd.readAsDataURL(b);});}catch(e){}})();";
        wv.evaluateJavascript(js, null);
      }
    });
  }
}