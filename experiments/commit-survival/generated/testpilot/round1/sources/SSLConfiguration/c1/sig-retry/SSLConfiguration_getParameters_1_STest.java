package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_STest {

    @Test
    public void testGetParameters() throws Exception {
        // Arrange – configure the SSLConfiguration instance via reflection
        SSLConfiguration config = new SSLConfiguration();

        // the real SSLConfiguration uses KeyStoreFactoryBean for these fields,
        // but for the purpose of the test we can inject simple String values
        // via reflection – the getParameters() method simply copies the field
        // values into the returned SSLParametersConfiguration object.
        setFieldValue(SSLConfiguration.class, config, "keyStore", "myKeystore");
        setFieldValue(SSLConfiguration.class, config, "keyStorePassword", "secret");
        setFieldValue(SSLConfiguration.class, config, "trustStore", "myTruststore");
        setFieldValue(SSLConfiguration.class, config, "trustStorePassword", "trustSecret");
        setFieldValue(SSLConfiguration.class, config, "verifyHostnames", false);
        setFieldValue(SSLConfiguration.class, config, "enableTLSv1_2", true);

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

    /**
     * Helper that writes a (possibly private) field value via reflection.
     */
    private static void setFieldValue(Class<?> clazz, Object instance, String fieldName, Object value) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }
}
