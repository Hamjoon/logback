package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the includedCipherSuites property should be null
        assertNull("Default includedCipherSuites should be null", config.getIncludedCipherSuites());

        // Define a sample comma‑separated list of cipher suites
        String expectedCipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";

        // Set the property using the public setter (assumed to exist)
        config.setIncludedCipherSuites(expectedCipherSuites);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value set via setter",
                     expectedCipherSuites,
                     config.getIncludedCipherSuites());

        // Additionally, verify that the getter does not return a different value
        assertThat("Getter should match the expected string",
                   config.getIncludedCipherSuites(),
                   Matchers.equalTo(expectedCipherSuites));
    }
}
