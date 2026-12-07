package com.itsabu.universalappmanager;
import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
/** Fetches per-package JSON from the public app registry, with bounded responses and offline cache. */
final class ConfigClient {
 private static final String BASE="https://raw.githubusercontent.com/itsabu28-glitch/Universal-App-Manager/main/";
 private static final int MAX_BYTES=262144;
 private static final String PREFS="uam_remote_config";
 private ConfigClient(){}
 static JSONObject fetchConfigForPackage(Context context,String packageName)throws Exception{
  String key="config_"+packageName;
  try{
   JSONObject registry=getJson("config/apps.json");
   if(registry.optInt("schemaVersion",-1)!=1)throw new IllegalStateException("Unsupported registry schema");
   JSONArray apps=registry.optJSONArray("apps");if(apps==null)throw new IllegalStateException("Registry apps missing");
   String path=null;
   for(int i=0;i<apps.length();i++){
    JSONObject a=apps.optJSONObject(i);
    if(a!=null&&packageName.equals(a.optString("packageName"))){
     if(!a.optBoolean("enabled",false))throw new NotRegisteredException("This package is disabled in the app registry");
     path=a.optString("configPath","");break;
    }
   }
   if(path==null)throw new NotRegisteredException("This package is not registered");
   if(!path.matches("config/[A-Za-z0-9._/-]+\\.json")||path.contains(".."))throw new IllegalStateException("Invalid config path");
   JSONObject config=getJson(path);ConfigValidator.validate(config);
   context.getApplicationContext().getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(key,config.toString()).apply();
   return config;
  }catch(NotRegisteredException e){throw e;}
  catch(Exception e){
   String cached=context.getApplicationContext().getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(key,null);
   if(cached!=null){JSONObject c=new JSONObject(cached);ConfigValidator.validate(c);return c;}throw e;
  }
 }
 private static JSONObject getJson(String path)throws Exception{
  HttpURLConnection c=null;
  try{
   c=(HttpURLConnection)new URL(BASE+path).openConnection();c.setRequestMethod("GET");c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setUseCaches(false);c.setInstanceFollowRedirects(false);c.setRequestProperty("Accept","application/json");
   int status=c.getResponseCode();if(status<200||status>=300)throw new IllegalStateException("Config HTTP "+status);
   try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>MAX_BYTES)throw new IllegalStateException("Config too large");out.write(b,0,n);}
    return new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
   }
  }finally{if(c!=null)c.disconnect();}
 }
 private static final class NotRegisteredException extends Exception {
  NotRegisteredException(String message){super(message);}
 }
}
