package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
 */
public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    @Test
    public void testSetIncludedProtocols() throws Exception {
        // Arrange: create the configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list that contains spaces around the commas.
        config.setIncludedProtocols("TLSv1.2, TLSv1.3 ,TLSv1.1");

        // Assert: the private field 'includedProtocols' must contain the trimmed values
        // in the order they were supplied.
        Field field = SSLParametersConfiguration.class.getDeclaredField("includedProtocols");
        field.setAccessible(true);
        String[] actual = (String[]) field.get(config);

        String[] expected = new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.1" };
        assertArrayEquals("The included protocols should be parsed and trimmed correctly", expected, actual);
    }
}
