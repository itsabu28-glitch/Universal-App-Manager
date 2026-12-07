package com.itsabu.universalappmanager;

import org.json.JSONObject;
import org.junit.Test;

public class ConfigValidatorTest {
    private JSONObject config(String extra) throws Exception {
        return new JSONObject("{\"schemaVersion\":1,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}" + extra + "}");
    }

    @Test public void acceptsValidMinimalConfig() throws Exception {
        ConfigValidator.validate(config(""));
    }

    @Test public void acceptsValidHttpsSocialLink() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"enabled\":true,\"label\":\"Website\",\"url\":\"https://example.org/community\"}]"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnknownSchema() throws Exception {
        ConfigValidator.validate(new JSONObject("{\"schemaVersion\":2,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}}"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnsafeSocialUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"url\":\"javascript:alert(1)\"}]"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsPlainHttpSocialUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"url\":\"http://example.org\"}]"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUrlWithEmbeddedCredentials() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"url\":\"https://user:pass@example.org\"}]"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEnabledLinkWithoutUrl() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{\"enabled\":true,\"label\":\"Website\"}]"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsTooManySocialLinks() throws Exception {
        ConfigValidator.validate(config(",\"socialLinks\":[{}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}]"));
    }
}
