package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedCipherSuites(String)}.
 */
public class SSLParametersConfiguration_setExcludedCipherSuites_11_STest {

    @Test
    public void testSetExcludedCipherSuites() throws Exception {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String input = " TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA ";

        // Act
        config.setExcludedCipherSuites(input);

        // Assert – use reflection to read the private field 'excludedCipherSuites'
        Field field = SSLParametersConfiguration.class.getDeclaredField("excludedCipherSuites");
        field.setAccessible(true);
        String[] actual = (String[]) field.get(config);

        // Expected array – order should be preserved and whitespace trimmed
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        assertThat("The excludedCipherSuites field should contain the parsed cipher suite names",
                actual, Matchers.arrayContaining(expected));
    }
}
