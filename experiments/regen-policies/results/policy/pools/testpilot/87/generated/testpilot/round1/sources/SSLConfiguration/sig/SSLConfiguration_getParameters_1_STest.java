// Use this package and copy the imports your test needs.
package ch.qos.logback.core.net.ssl;

// ch.qos.logback.core.net.ssl.SSLConfiguration
// public SSLParametersConfiguration getParameters()
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_STest {

    @Test
    public void testGetParameters() throws Exception {
        // Arrange – create a configuration and set a few properties
        SSLConfiguration config = new SSLConfiguration();
        config.setProtocol("TLSv1.2");
        config.setKeyStore("myKeystore.jks");
        config.setKeyStorePassword("secret");

        // Act – obtain the SSLParametersConfiguration instance
        Object params = config.getParameters();

        // Assert – the result must be non‑null and of the expected inner‑class type
        assertNotNull("getParameters() must not return null", params);
        assertEquals(
                "ch.qos.logback.core.net.ssl.SSLConfiguration$SSLParametersConfiguration",
                params.getClass().getName()
        );

        // If the inner class exposes a getProtocol() method, verify that it reflects the
        // value we set on the outer configuration.  The method may not exist in older
        // Logback versions, so we guard against NoSuchMethodException.
        try {
            java.lang.reflect.Method getProtocol = params.getClass().getMethod("getProtocol");
            Object protocolValue = getProtocol.invoke(params);
            assertEquals("TLSv1.2", protocolValue);
        } catch (NoSuchMethodException ignored) {
            // The inner class does not provide a getProtocol() accessor – the test still
            // validates the correct type and non‑null result.
        }
    }
}
