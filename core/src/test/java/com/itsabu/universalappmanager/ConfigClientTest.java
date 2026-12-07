package com.itsabu.universalappmanager;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigClientTest {
    private JSONObject registry(String entries) throws Exception {
        return new JSONObject("{\"schemaVersion\":1,\"apps\":[" + entries + "]}");
    }
    private String entry(String id, String pkg, String enabled, String path) {
        return "{\"id\":\"" + id + "\",\"packageName\":\"" + pkg + "\",\"enabled\":" + enabled
                + ",\"configPath\":\"" + path + "\",\"expectedSigningCertificateSha256\":\"\"}";
    }
    @Test public void resolvesExactPackageRegistration() throws Exception {
        ConfigClient.RegistryEntry result = ConfigClient.resolveRegistryEntry(
                registry(entry("one", "com.example.one", "true", "config/one.json")
                        + "," + entry("two", "com.example.two", "true", "config/two.json")), "com.example.two");
        assertEquals("config/two.json", result.configPath);
    }
    @Test(expected = Exception.class) public void rejectsUnknownPackage() throws Exception {
        ConfigClient.resolveRegistryEntry(registry(entry("one", "com.example.one", "true", "config/one.json")), "com.example.missing");
    }
    @Test(expected = Exception.class) public void rejectsDisabledPackage() throws Exception {
        ConfigClient.resolveRegistryEntry(registry(entry("one", "com.example.one", "false", "config/one.json")), "com.example.one");
    }
    @Test(expected = Exception.class) public void rejectsDuplicatePackageRegistration() throws Exception {
        String item = entry("one", "com.example.one", "true", "config/one.json");
        ConfigClient.resolveRegistryEntry(registry(item + "," + entry("two", "com.example.one", "true", "config/two.json")), "com.example.one");
    }
    @Test(expected = Exception.class) public void rejectsDuplicateRegistryIds() throws Exception {
        ConfigClient.resolveRegistryEntry(registry(entry("same", "com.example.one", "true", "config/one.json")
                + "," + entry("same", "com.example.two", "true", "config/two.json")), "com.example.two");
    }
    @Test(expected = Exception.class) public void rejectsStringEnabledFlag() throws Exception {
        ConfigClient.resolveRegistryEntry(registry(entry("one", "com.example.one", "\"true\"", "config/one.json")), "com.example.one");
    }
    @Test(expected = Exception.class) public void rejectsInvalidAndroidPackageName() throws Exception {
        ConfigClient.resolveRegistryEntry(registry(entry("bad", "com.1example.app", "true", "config/app.json")), "com.1example.app");
    }
    @Test(expected = Exception.class) public void rejectsPathTraversal() throws Exception {
        ConfigClient.resolveRegistryEntry(registry(entry("one", "com.example.one", "true", "config/../secret.json")), "com.example.one");
    }
    @Test(expected = Exception.class) public void rejectsMalformedFingerprint() throws Exception {
        ConfigClient.resolveRegistryEntry(registry("{\"id\":\"demo\",\"packageName\":\"com.example.one\","
                + "\"enabled\":true,\"configPath\":\"config/one.json\",\"expectedSigningCertificateSha256\":\"bad\"}"), "com.example.one");
    }
    @Test public void acceptsFreshCacheWithinSevenDays() {
        assertTrue(ConfigClient.isCacheFresh(1_000L, 1_000L + 7L * 24 * 60 * 60 * 1000));
    }
    @Test public void rejectsExpiredCache() {
        assertFalse(ConfigClient.isCacheFresh(1_000L, 1_001L + 7L * 24 * 60 * 60 * 1000));
    }
    @Test public void rejectsMissingOrFutureCacheTimestamp() {
        assertFalse(ConfigClient.isCacheFresh(0L, 10_000L));
        assertFalse(ConfigClient.isCacheFresh(20_000L, 10_000L));
    }
    @Test(expected = ConfigClient.PermanentConfigException.class)
    public void invalidRemoteConfigIsPermanentAndCannotUseStaleCache() throws Exception {
        ConfigClient.validateRemoteConfig(new JSONObject("{\"schemaVersion\":1,\"popup\":{\"title\":123,\"message\":\"hello\"}}"));
    }
    @Test public void recognizesTemporaryHttpStatuses() {
        assertTrue(ConfigClient.isTransientHttpStatus(408));
        assertTrue(ConfigClient.isTransientHttpStatus(425));
        assertTrue(ConfigClient.isTransientHttpStatus(429));
        assertTrue(ConfigClient.isTransientHttpStatus(503));
    }
    @Test public void keepsClientErrorsPermanent() {
        assertFalse(ConfigClient.isTransientHttpStatus(400));
        assertFalse(ConfigClient.isTransientHttpStatus(401));
        assertFalse(ConfigClient.isTransientHttpStatus(403));
        assertFalse(ConfigClient.isTransientHttpStatus(404));
    }
}
