package com.itsabu.universalappmanager;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class UpdatePolicyTest {
    @Test public void detectsOptionalUpdate() throws Exception {
        JSONObject config = new JSONObject("{\"enabled\":true,\"update\":{\"enabled\":true,\"minimumVersionCode\":2,\"latestVersionCode\":4,\"downloadUrl\":\"https://example.org/app.apk\"}}");
        assertEquals(UpdatePolicy.Status.UPDATE_AVAILABLE, UpdatePolicy.evaluate(config, 3).status);
    }
    @Test public void detectsMinimumVersionRequirement() throws Exception {
        JSONObject config = new JSONObject("{\"enabled\":true,\"update\":{\"enabled\":true,\"minimumVersionCode\":3,\"latestVersionCode\":4,\"downloadUrl\":\"https://example.org/app.apk\"}}");
        assertEquals(UpdatePolicy.Status.MINIMUM_VERSION_REQUIRED, UpdatePolicy.evaluate(config, 2).status);
    }
    @Test public void reportsCurrentVersion() throws Exception {
        JSONObject config = new JSONObject("{\"enabled\":true,\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":3,\"downloadUrl\":\"https://example.org/app.apk\"}}");
        assertEquals(UpdatePolicy.Status.CURRENT, UpdatePolicy.evaluate(config, 3).status);
    }
    @Test public void rootDisabledSwitchDisablesUpdatePolicy() throws Exception {
        JSONObject config = new JSONObject("{\"enabled\":false,\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":2,\"downloadUrl\":\"https://example.org/app.apk\"}}");
        assertEquals(UpdatePolicy.Status.DISABLED, UpdatePolicy.evaluate(config, 1).status);
    }
    @Test(expected = IllegalArgumentException.class) public void rejectsNonHttpsUpdateUrl() throws Exception {
        JSONObject config = new JSONObject("{\"enabled\":true,\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":2,\"downloadUrl\":\"http://example.org/app.apk\"}}");
        UpdatePolicy.evaluate(config, 1);
    }
    @Test(expected = IllegalArgumentException.class) public void requiresDownloadUrlForAvailableUpdate() throws Exception {
        JSONObject config = new JSONObject("{\"enabled\":true,\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":2}}");
        UpdatePolicy.evaluate(config, 1);
    }
    @Test(expected = IllegalArgumentException.class) public void rejectsNegativeInstalledVersion() throws Exception {
        UpdatePolicy.evaluate(new JSONObject(), -1);
    }
    @Test(expected = IllegalArgumentException.class) public void rejectsStringRootEnabledFlag() throws Exception {
        UpdatePolicy.evaluate(new JSONObject("{\"enabled\":\"false\"}"), 1);
    }
    @Test(expected = IllegalArgumentException.class) public void rejectsNonObjectUpdatePolicy() throws Exception {
        UpdatePolicy.evaluate(new JSONObject("{\"enabled\":true,\"update\":\"enabled\"}"), 1);
    }
    @Test(expected = IllegalArgumentException.class) public void rejectsNonStringUpdateMessage() throws Exception {
        UpdatePolicy.evaluate(new JSONObject("{\"enabled\":true,\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":2,\"downloadUrl\":\"https://example.org/app.apk\",\"message\":123}}"), 1);
    }
}
