package com.makakaplay.color;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.Toast;
import android.util.Base64;
import java.io.*;

public class MainActivity extends Activity {
  private WebView web;
  private ValueCallback<Uri[]> chooser;
  private byte[] pending;
  private static final String HOME="https://appassets.androidplatform.net/index.html";
  @Override public void onCreate(Bundle b) {
    super.onCreate(b); web=new WebView(this); setContentView(web);
    WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(true); s.setSupportZoom(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    web.addJavascriptInterface(new Object(){@JavascriptInterface public void save(String name,String mime,String data){
      if(name==null || !name.matches("MAKAK-COLOR-[a-zA-Z0-9._-]{1,120}") || !("image/png".equals(mime)||"application/json".equals(mime)) || data==null || data.length()>28*1024*1024)return;
      try{byte[] bytes=Base64.decode(data,Base64.DEFAULT);runOnUiThread(()->{if(pending!=null)return;pending=bytes;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name);try{startActivityForResult(i,42);}catch(Exception e){pending=null;toast("Не удалось открыть сохранение");}});}catch(Exception ignored){}
    }},"MakakNative");
    web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !HOME.equals(r.getUrl().toString());}
      @Override public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){
        if(HOME.equals(r.getUrl().toString()))try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(IOException ignored){}
        return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",null,new ByteArrayInputStream(new byte[0]));
      }
    });
    web.setWebChromeClient(new WebChromeClient(){
      @Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> c,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=c;try{startActivityForResult(p.createIntent(),41);return true;}catch(Exception e){chooser=null;return false;}}
    });web.loadUrl(HOME);
  }
  private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
  @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==41&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));chooser=null;}if(request==42){byte[] bytes=pending;pending=null;if(result==RESULT_OK&&data!=null&&bytes!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException();out.write(bytes);toast("Файл сохранён");}catch(Exception e){toast("Ошибка сохранения");}}}}
  @Override public void onBackPressed(){web.evaluateJavascript("(()=>{if(!document.getElementById('replay').hidden){closeReplay();return true}if(!document.getElementById('settings').hidden){closeSettings();return true}if(!document.getElementById('studio').hidden){closeStudio();return true}if(!document.getElementById('viewer').hidden){closeViewer();return true}if(!document.getElementById('complete').hidden){document.getElementById('complete').hidden=true;return true}if(!document.getElementById('game').hidden){home();return true}return false})()",v->{if("false".equals(v))finish();});}
}
