package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfiguration#getParameters()}.
 */
public class SSLConfiguration_getParameters_1_STest {

    @Test
    public void testGetParameters() throws Exception {
        // Arrange: create a configuration and set a known protocol value
        SSLConfiguration config = new SSLConfiguration();
        String expectedProtocol = "TLSv1.2";
        config.setProtocol(expectedProtocol);

        // Act: obtain the SSLParametersConfiguration instance
        Object parameters = config.getParameters();

        // Assert: the returned object is not null
        assertNotNull("getParameters() must not return null", parameters);

        // The inner class is package‑private, so we check the type via reflection
        Class<?> innerClass = Class.forName(
                "ch.qos.logback.core.net.ssl.SSLConfiguration$SSLParametersConfiguration");
        assertTrue("Returned object should be an instance of SSLConfiguration.SSLParametersConfiguration",
                innerClass.isInstance(parameters));

        // Use reflection to read the private 'protocol' field from the parameters object
        Field protocolField = parameters.getClass().getDeclaredField("protocol");
        protocolField.setAccessible(true);
        Object actualProtocol = protocolField.get(parameters);

        // Verify that the protocol stored in the parameters matches the one we set
        assertEquals("The protocol inside SSLParametersConfiguration should match the one set on SSLConfiguration",
                expectedProtocol, actualProtocol);
    }
}
