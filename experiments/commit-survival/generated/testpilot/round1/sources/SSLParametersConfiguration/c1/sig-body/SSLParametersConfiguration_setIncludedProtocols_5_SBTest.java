package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBTest {

    @Test
    public void testSetIncludedProtocols() throws Exception {
        // Arrange: create the configuration object
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set the included protocols string
        String protocols = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(protocols);

        // Assert: the private field 'includedProtocols' must contain the exact string we set
        Field field = SSLParametersConfiguration.class.getDeclaredField("includedProtocols");
        field.setAccessible(true);
        Object actual = field.get(config);
        assertEquals("The includedProtocols field should be set to the supplied string",
                     protocols, actual);
    }
}
