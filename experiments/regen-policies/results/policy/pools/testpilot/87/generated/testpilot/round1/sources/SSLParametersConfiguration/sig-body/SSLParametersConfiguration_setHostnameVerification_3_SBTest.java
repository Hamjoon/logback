package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setHostnameVerification_3_SBTest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // set to true and verify internal state
        config.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting true",
                (Boolean) getPrivateField(config, "hostnameVerification"));

        // set to false and verify internal state
        config.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting false",
                (Boolean) getPrivateField(config, "hostnameVerification"));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
