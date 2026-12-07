package com.itsabu.universalappmanager;
import org.json.JSONObject;
/** Evaluates update metadata only. The host app remains responsible for its update UX and installation. */
public final class UpdatePolicy {
    public enum Status { DISABLED, CURRENT, UPDATE_AVAILABLE, MINIMUM_VERSION_REQUIRED }
    public static final class Result {
        public final Status status;
        public final long latestVersionCode;
        public final long minimumVersionCode;
        public final String downloadUrl;
        public final String message;
        private Result(Status s,long latest,long minimum,String url,String text) {
            status=s; latestVersionCode=latest; minimumVersionCode=minimum;
            downloadUrl=url; message=text;
        }
    }
    private UpdatePolicy() {}
    public static Result evaluate(JSONObject config,long installedVersionCode) {
        JSONObject update=config==null?null:config.optJSONObject("update");
        if(update==null||!update.optBoolean("enabled",false))
            return new Result(Status.DISABLED,installedVersionCode,0,"","");
        long latest=update.optLong("latestVersionCode",installedVersionCode);
        long minimum=update.optLong("minimumVersionCode",0);
        if(latest<0||minimum<0||minimum>latest)
            throw new IllegalArgumentException("Invalid update version policy");
        String url=update.optString("downloadUrl","");
        if(!url.isEmpty()&&!url.startsWith("https://"))
            throw new IllegalArgumentException("Update download URL must use HTTPS");
        String message=update.optString("message","Update available");
        Status status=installedVersionCode<minimum?Status.MINIMUM_VERSION_REQUIRED:
                installedVersionCode<latest?Status.UPDATE_AVAILABLE:Status.CURRENT;
        return new Result(status,latest,minimum,url,message);
    }
}
