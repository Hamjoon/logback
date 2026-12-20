package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_STest {

    @Test
    public void testGetParameters() throws Exception {
        // Arrange – configure the SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();
        config.setKeyStore("myKeystore");
        config.setKeyStorePassword("secret");
        config.setTrustStore("myTruststore");
        config.setTrustStorePassword("trustSecret");
        config.setVerifyHostnames(false);
        config.setEnableTLSv1_2(true);

        // Act – obtain the SSLParametersConfiguration object
        Object params = config.getParameters();

        // Assert – the object is not null and its fields reflect the configuration
        assertNotNull("getParameters() must not return null", params);
        Class<?> pc = params.getClass();

        assertEquals("myKeystore", getFieldValue(pc, params, "keyStore"));
        assertEquals("secret", getFieldValue(pc, params, "keyStorePassword"));
        assertEquals("myTruststore", getFieldValue(pc, params, "trustStore"));
        assertEquals("trustSecret", getFieldValue(pc, params, "trustStorePassword"));
        assertEquals(false, getFieldValue(pc, params, "verifyHostnames"));
        assertEquals(true, getFieldValue(pc, params, "enableTLSv1_2"));
    }

    /**
     * Helper that reads a (possibly private) field value via reflection.
     */
    private static Object getFieldValue(Class<?> clazz, Object instance, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(instance);
    }
}
