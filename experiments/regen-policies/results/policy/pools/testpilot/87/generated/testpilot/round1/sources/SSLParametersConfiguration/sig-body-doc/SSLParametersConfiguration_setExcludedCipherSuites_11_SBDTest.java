package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of cipher suite names
        String cipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(cipherSuites);

        // Assert: the internal representation should be split and trimmed correctly
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        assertArrayEquals(
                "Excluded cipher suites should be split on commas and whitespace trimmed",
                expected,
                config.getExcludedCipherSuites()
        );
    }
}
