package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBTest {

    @Test
    public void testSetIncludedProtocols() throws Exception {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String expected = "TLSv1.2,TLSv1.3";

        // Act
        config.setIncludedProtocols(expected);

        // Assert – use reflection to verify the private field was set correctly
        Field field = SSLParametersConfiguration.class.getDeclaredField("includedProtocols");
        field.setAccessible(true);
        String actual = (String) field.get(config);
        assertEquals("The includedProtocols field should contain the value passed to setIncludedProtocols",
                     expected, actual);
    }
}
