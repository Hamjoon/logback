package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBDTest {

    @Test
    public void testSetExcludedProtocols() throws Exception {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String protocols = "TLSv1,TLSv1.1,TLSv1.2";

        // Act
        config.setExcludedProtocols(protocols);

        // Assert – the getter should return exactly the string that was set.
        assertEquals("The excluded protocols string should be stored unchanged",
                protocols, config.getExcludedProtocols());

        // Assert – the internal array representation (created lazily) should reflect the split values.
        // The method that returns the array is not public, so we obtain it via reflection.
        Method getArrayMethod = SSLParametersConfiguration.class
                .getDeclaredMethod("getExcludedProtocolsArray");
        getArrayMethod.setAccessible(true);
        String[] actualArray = (String[]) getArrayMethod.invoke(config);

        String[] expectedArray = protocols.split("\\s*,\\s*");
        assertArrayEquals("The excluded protocols array should match the split string",
                expectedArray, actualArray);
    }
}
