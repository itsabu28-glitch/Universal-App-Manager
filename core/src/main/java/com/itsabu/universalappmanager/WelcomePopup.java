package com.itsabu.universalappmanager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
/** Configurable native welcome/social popup. */
final class WelcomePopup {
 private WelcomePopup(){}
 static void showIfEnabled(Activity a,JSONObject c){
  if(a==null||a.isFinishing()||a.isDestroyed()||c==null||!c.optBoolean("enabled",true))return;
  JSONObject p=c.optJSONObject("popup");if(p==null||!p.optBoolean("enabled",true)||!p.optBoolean("showOnFirstLaunch",true)||!UniversalAppManager.shouldShowWelcome(a))return;
  LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);int pad=(int)(20*a.getResources().getDisplayMetrics().density);box.setPadding(pad,pad/2,pad,0);
  TextView msg=new TextView(a);msg.setText(p.optString("message",""));msg.setTextSize(16);box.addView(msg);
  CheckBox never=new CheckBox(a);never.setText("Don't show this again");never.setVisibility(p.optBoolean("allowDontShowAgain",true)?View.VISIBLE:View.GONE);box.addView(never);
  AlertDialog d=new AlertDialog.Builder(a).setTitle(p.optString("title","Welcome")).setView(box).setPositiveButton("Close",(dialog,w)->{
   if(never.isChecked()||!p.optBoolean("showAgainAfterClose",true))UniversalAppManager.setDontShowWelcomeAgain(a,true);
  }).create();
  JSONArray links=c.optJSONArray("socialLinks");
  if(links!=null)for(int i=0;i<links.length();i++){JSONObject l=links.optJSONObject(i);if(l==null||!l.optBoolean("enabled",false))continue;String u=l.optString("url","");if(!u.startsWith("https://")&&!u.startsWith("http://"))continue;Button b=new Button(a);b.setText(l.optString("label","Open link"));b.setOnClickListener(v->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception ignored){}});box.addView(b);}
  d.show();
 }
}