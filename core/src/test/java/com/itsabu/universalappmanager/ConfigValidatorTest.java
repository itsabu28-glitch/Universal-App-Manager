package com.itsabu.universalappmanager;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class ConfigValidatorTest {
 @Test public void acceptsValidMinimalConfig() throws Exception {
  ConfigValidator.validate(new JSONObject("{\"schemaVersion\":1,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}}"));
 }
 @Test(expected=IllegalArgumentException.class) public void rejectsUnknownSchema() throws Exception {
  ConfigValidator.validate(new JSONObject("{\"schemaVersion\":2,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"}}"));
 }
 @Test(expected=IllegalArgumentException.class) public void rejectsUnsafeSocialUrl() throws Exception {
  ConfigValidator.validate(new JSONObject("{\"schemaVersion\":1,\"popup\":{\"title\":\"Hi\",\"message\":\"Welcome\"},\"socialLinks\":[{\"url\":\"javascript:alert(1)\"}]}"));
 }
}
