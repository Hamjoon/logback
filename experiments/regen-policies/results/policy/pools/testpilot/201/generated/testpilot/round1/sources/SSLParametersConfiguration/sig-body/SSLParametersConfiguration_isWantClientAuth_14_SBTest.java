package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_isWantClientAuth_14_SBTest {

    @Test
    public void testIsWantClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // use reflection to manipulate the private field directly
        Field wantClientAuthField = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        wantClientAuthField.setAccessible(true);

        // set to Boolean.TRUE and verify getter
        wantClientAuthField.set(cfg, Boolean.TRUE);
        assertEquals("Getter should return Boolean.TRUE after field is set to true",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to Boolean.FALSE and verify getter
        wantClientAuthField.set(cfg, Boolean.FALSE);
        assertEquals("Getter should return Boolean.FALSE after field is set to false",
                Boolean.FALSE, cfg.isWantClientAuth());

        // reset to null and verify getter again
        wantClientAuthField.set(cfg, null);
        assertNull("Getter should return null after field is reset to null", cfg.isWantClientAuth());
    }
}
