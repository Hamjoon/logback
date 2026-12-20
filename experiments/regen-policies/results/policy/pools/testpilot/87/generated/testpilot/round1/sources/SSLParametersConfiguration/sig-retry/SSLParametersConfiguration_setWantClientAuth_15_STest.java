package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setWantClientAuth_15_STest {

    /**
     * Retrieves the value of the private {@code wantClientAuth} field from the
     * {@link SSLParametersConfiguration} instance using reflection.
     *
     * @param config the configuration instance
     * @return the current {@code Boolean} value of {@code wantClientAuth}
     * @throws Exception if reflection fails
     */
    private static Boolean getWantClientAuthViaReflection(SSLParametersConfiguration config) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state should be null (no preference set)
        assertNull("Initial wantClientAuth should be null",
                getWantClientAuthViaReflection(config));

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getWantClientAuthViaReflection(config));

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getWantClientAuthViaReflection(config));

        // reset to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null",
                getWantClientAuthViaReflection(config));
    }
}
