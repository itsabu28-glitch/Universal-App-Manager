package com.itsabu.universalappmanager;
import org.json.JSONArray;
import org.json.JSONObject;
final class ConfigValidator {
 private ConfigValidator() {}
 static void validate(JSONObject c) {
  if(c==null||c.optInt("schemaVersion",-1)!=1) throw new IllegalArgumentException("Unsupported configuration schema");
  JSONObject p=c.optJSONObject("popup");
  if(p==null) throw new IllegalArgumentException("Missing popup configuration");
  required(p,"title",120); required(p,"message",2000);
  JSONArray links=c.optJSONArray("socialLinks");
  if(links!=null) for(int i=0;i<links.length();i++){
   JSONObject l=links.optJSONObject(i); if(l==null) throw new IllegalArgumentException("Invalid social link");
   String u=l.optString("url","");
   if(!u.isEmpty()&&!u.startsWith("https://")&&!u.startsWith("http://")) throw new IllegalArgumentException("Social links must use HTTP(S)");
  }
 }
 private static void required(JSONObject o,String k,int max){String v=o.optString(k,null);if(v==null||v.trim().isEmpty()||v.length()>max)throw new IllegalArgumentException("Invalid field: "+k);}
}