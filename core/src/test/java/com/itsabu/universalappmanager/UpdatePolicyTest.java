package com.itsabu.universalappmanager;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpdatePolicyTest {
 @Test public void detectsOptionalUpdate() throws Exception {
  JSONObject c=new JSONObject("{\"update\":{\"enabled\":true,\"minimumVersionCode\":2,\"latestVersionCode\":4,\"downloadUrl\":\"https://example.org/app.apk\"}}");
  assertEquals(UpdatePolicy.Status.UPDATE_AVAILABLE,UpdatePolicy.evaluate(c,3).status);
 }
 @Test public void detectsMinimumVersionRequirement() throws Exception {
  JSONObject c=new JSONObject("{\"update\":{\"enabled\":true,\"minimumVersionCode\":3,\"latestVersionCode\":4}}");
  assertEquals(UpdatePolicy.Status.MINIMUM_VERSION_REQUIRED,UpdatePolicy.evaluate(c,2).status);
 }
 @Test(expected=IllegalArgumentException.class) public void rejectsNonHttpsUpdateUrl() throws Exception {
  JSONObject c=new JSONObject("{\"update\":{\"enabled\":true,\"minimumVersionCode\":1,\"latestVersionCode\":2,\"downloadUrl\":\"http://example.org/app.apk\"}}");
  UpdatePolicy.evaluate(c,1);
 }
}
