package com.itsabu.universalappmanager;

import org.json.JSONObject;
import org.junit.Test;

public class ConfigValidatorTest {
    private JSONObject config(String extra) throws Exception {
        return new JSONObject("{\"schemaVersion\":1,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}" + extra + "}");
    }
    @Test public void acceptsValidMinimalConfig() throws Exception { ConfigValidator.validate(config("")); }
    @Test public void acceptsValidHttpsSocialLink() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"enabled\":true,\"label\":\"Website\",\"url\":\"https://example.org/community\"}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsUnknownSchema() throws Exception {
        ConfigValidator.validate(new JSONObject("{\"schemaVersion\":2,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsStringSchemaVersion() throws Exception {
        ConfigValidator.validate(new JSONObject("{\"schemaVersion\":\"1\",\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsUnsafeSocialUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"url\":\"javascript:alert(1)\"}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsPlainHttpSocialUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"url\":\"http://example.org\"}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsUrlWithEmbeddedCredentials() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"url\":\"https://user:pass@example.org\"}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsEnabledLinkWithoutUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"enabled\":true,\"label\":\"Website\"}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsTooManySocialLinks() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsInvalidEnabledUpdatePolicy() throws Exception {
        ConfigValidator.validate(config(",\"update\":{\"enabled\":true,\"minimumVersionCode\":2,\"latestVersionCode\":1,\"downloadUrl\":\"https://example.org/app.apk\"}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsHttpAvatarUrl() throws Exception {
        ConfigValidator.validate(config(",\"profile\":{\"avatarUrl\":\"http://example.org/avatar.png\"}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsFractionalVersionCode() throws Exception {
        ConfigValidator.validate(config(",\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":2.5,\"downloadUrl\":\"https://example.org/app.apk\"}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsNonStringPopupTitle() throws Exception {
        ConfigValidator.validate(new JSONObject("{\"schemaVersion\":1,\"popup\":{\"title\":123,\"message\":\"Welcome\"}}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsStringInsteadOfBooleanFlag() throws Exception {
        ConfigValidator.validate(new JSONObject("{\"schemaVersion\":1,\"enabled\":\"false\",\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsNonStringSocialUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"enabled\":true,\"url\":123}]"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsNullOptionalString() throws Exception {
        ConfigValidator.validate(config(",\"profile\":{\"displayName\":null}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsNonArraySocialLinks() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":{\"enabled\":true}"));
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsNonObjectProfile() throws Exception {
        ConfigValidator.validate(config(",\"profile\":\"profile\""));
    }
}
