package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

// ch.qos.logback.core.net.ssl.SSLConfiguration
// public SSLParametersConfiguration getParameters()
public class SSLConfiguration_getParameters_1_STest {

    @Test
    public void testGetParameters() throws Exception {
        // Create a fresh configuration and verify the default parameters
        SSLConfiguration config = new SSLConfiguration();
        Object defaultParams = config.getParameters();
        assertNotNull("Default parameters object must not be null", defaultParams);

        Class<?> paramsClass = defaultParams.getClass();
        Method needMethod = paramsClass.getMethod("isNeedClientAuth");
        Method wantMethod = paramsClass.getMethod("isWantClientAuth");

        // By default both flags should be false
        assertFalse("needClientAuth should be false by default", (Boolean) needMethod.invoke(defaultParams));
        assertFalse("wantClientAuth should be false by default", (Boolean) wantMethod.invoke(defaultParams));

        // Set the flags on the configuration
        config.setNeedClientAuth(true);
        config.setWantClientAuth(true);

        // Retrieve the parameters again and verify the flags are reflected
        Object updatedParams = config.getParameters();
        assertNotNull("Updated parameters object must not be null", updatedParams);
        assertTrue("needClientAuth should be true after setting", (Boolean) needMethod.invoke(updatedParams));
        assertTrue("wantClientAuth should be true after setting", (Boolean) wantMethod.invoke(updatedParams));
    }
}
