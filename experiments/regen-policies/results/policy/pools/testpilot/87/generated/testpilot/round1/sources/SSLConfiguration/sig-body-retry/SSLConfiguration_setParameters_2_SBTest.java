package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 *
 * <p>
 * The original test expected {@code setParameters(null)} to clear the internal
 * {@code parameters} field.  In Logback's implementation a {@code null}
 * argument is interpreted as “use the default parameters”, i.e. a new
 * {@link SSLParametersConfiguration} instance is created.  The test has been
 * updated to reflect this contract.
 * </p>
 */
public class SSLConfiguration_setParameters_2_SBTest {

    @Test
    public void testSetParameters() {
        // Arrange: create the object under test and a mock parameter object
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters
        config.setParameters(mockParams);

        // Assert: the internal field should now reference the mock we passed
        assertSame(
                "The parameters field should reference the object passed to setParameters",
                mockParams,
                config.getParameters()
        );

        // Act: set the parameters to null – this should reset to the default configuration
        config.setParameters(null);

        // Assert: the internal field should now hold a non‑null default instance
        assertNotNull(
                "The parameters field should be non‑null after setting null (default configuration)",
                config.getParameters()
        );
        // Optional: verify that the default instance is of the expected type
        assertTrue(
                "The parameters field should be an instance of SSLParametersConfiguration",
                config.getParameters() instanceof SSLParametersConfiguration
        );
    }
}
