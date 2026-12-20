package ch.qos.logback.core.net.ssl;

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
        // in the order they were supplied. The field may be a String or a String[],
        // so handle both cases.
        Field field = SSLParametersConfiguration.class.getDeclaredField("includedProtocols");
        field.setAccessible(true);
        Object rawValue = field.get(config);

        String[] actual;
        if (rawValue instanceof String) {
            // The field stores a single String – split it on commas and trim.
            actual = ((String) rawValue).split("\\s*,\\s*");
        } else if (rawValue instanceof String[]) {
            // The field already stores an array.
            actual = (String[]) rawValue;
        } else {
            fail("Unexpected type for includedProtocols field: " + 
                 (rawValue == null ? "null" : rawValue.getClass()));
            return; // unreachable, but keeps the compiler happy
        }

        String[] expected = new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.1" };
        assertArrayEquals(
                "The included protocols should be parsed and trimmed correctly",
                expected,
                actual);
    }
}
