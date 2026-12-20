package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBDTest {

    @Test
    public void testSetExcludedProtocols() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String protocols = "TLSv1,TLSv1.1, TLSv1.2";

        // Act
        config.setExcludedProtocols(protocols);

        // Assert – the raw string value must be stored unchanged
        assertEquals("The excluded protocols string should be stored unchanged",
                protocols, config.getExcludedProtocols());

        // Assert – if the class also exposes an array view, verify it is split and trimmed.
        // The reflective call makes the test robust against the method being absent.
        try {
            java.lang.reflect.Method arrayMethod =
                    SSLParametersConfiguration.class.getMethod("getExcludedProtocolsArray");
            Object result = arrayMethod.invoke(config);
            assertTrue("Result should be a String[]", result instanceof String[]);
            String[] actualArray = (String[]) result;
            String[] expectedArray = new String[] {"TLSv1", "TLSv1.1", "TLSv1.2"};
            assertArrayEquals("The excluded protocols array should be split and trimmed",
                    expectedArray, actualArray);
        } catch (NoSuchMethodException ignored) {
            // The array accessor does not exist – the string getter test is sufficient.
        } catch (Exception e) {
            fail("Unexpected exception while invoking getExcludedProtocolsArray: " + e);
        }
    }
}
