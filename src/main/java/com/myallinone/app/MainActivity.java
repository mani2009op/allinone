package com.myallinone.app;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.*;
import java.io.OutputStream;

public class MainActivity extends Activity {
  WebView w; ValueCallback<Uri[]> cb;
  protected void onCreate(Bundle s){
    super.onCreate(s);
    w=new WebView(this);
    FrameLayout root=new FrameLayout(this); root.addView(w); setContentView(root);
    if(Build.VERSION.SDK_INT>=30) root.setOnApplyWindowInsetsListener((v,i)->{
      android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime());
      v.setPadding(b.left,b.top,b.right,b.bottom); return i; });
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.addJavascriptInterface(new Bridge(),"App");
    w.setWebViewClient(new WebViewClient(){
      public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
        if("file".equals(r.getUrl().getScheme())) return false;
        try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}
        return true; }});
    w.setWebChromeClient(new WebChromeClient(){
      public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
        if(cb!=null) cb.onReceiveValue(null);
        cb=c;
        Intent i=p.createIntent();
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
        try{startActivityForResult(i,1);}catch(Exception e){cb=null;return false;}
        return true; }});
    w.loadUrl("file:///android_asset/index.html");
  }
  protected void onActivityResult(int q,int res,Intent d){
    if(cb==null) return;
    Uri[] r=null;
    if(res==RESULT_OK&&d!=null){
      ClipData c=d.getClipData();
      if(c!=null){r=new Uri[c.getItemCount()];for(int i=0;i<r.length;i++)r[i]=c.getItemAt(i).getUri();}
      else if(d.getData()!=null) r=new Uri[]{d.getData()};
    }
    cb.onReceiveValue(r); cb=null;
  }
  public void onBackPressed(){
    w.evaluateJavascript("document.getElementById('bk')?(document.getElementById('bk').click(),1):0",r->{if("0".equals(r))finish();});
  }
  void toast(String m){runOnUiThread(()->Toast.makeText(this,m,Toast.LENGTH_LONG).show());}
  class Bridge{
    @JavascriptInterface public void save(String name,String mime,String data){
      try{
        ContentValues v=new ContentValues();
        v.put(MediaStore.Downloads.DISPLAY_NAME,name); v.put(MediaStore.Downloads.MIME_TYPE,mime);
        Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
        try(OutputStream o=getContentResolver().openOutputStream(u)){o.write(Base64.decode(data,Base64.DEFAULT));}
        toast("Download फ़ोल्डर में सेव हुआ");
      }catch(Exception e){toast("सेव नहीं हुआ");}
    }
    @JavascriptInterface public void copy(String t){
      ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("t",t));
    }
  }
}
