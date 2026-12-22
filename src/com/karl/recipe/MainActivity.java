package com.karl.recipe;
import android.app.Activity;import android.content.Intent;import android.net.Uri;import android.os.Bundle;
import android.webkit.*;import android.widget.Toast;import java.io.OutputStream;
public class MainActivity extends Activity {
  WebView w; ValueCallback<Uri[]> pick; String data;
  protected void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
    w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);
    w.addJavascriptInterface(this,"Android");
    w.setWebChromeClient(new WebChromeClient(){
      public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
        if(pick!=null)pick.onReceiveValue(null);pick=c;
        try{startActivityForResult(p.createIntent(),1);}catch(Exception e){pick=null;return false;}return true;}});
    w.loadUrl("file:///android_asset/index.html");}
  @JavascriptInterface public void save(String s){data=s;
    Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);
    i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"my-recipes.json");startActivityForResult(i,2);}
  @JavascriptInterface public void open(String u){if(u.startsWith("https://"))try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception e){}}
  protected void onActivityResult(int q,int r,Intent d){
    if(q==1&&pick!=null){pick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r,d));pick=null;}
    if(q==2&&r==RESULT_OK&&d!=null&&data!=null)try{OutputStream o=getContentResolver().openOutputStream(d.getData());
      o.write(data.getBytes("UTF-8"));o.close();Toast.makeText(this,"Backup saved",0).show();}
      catch(Exception e){Toast.makeText(this,"Backup failed",1).show();}}
  public void onBackPressed(){w.evaluateJavascript("back()",new ValueCallback<String>(){
    public void onReceiveValue(String v){if(!"true".equals(v))finish();}});}
}
