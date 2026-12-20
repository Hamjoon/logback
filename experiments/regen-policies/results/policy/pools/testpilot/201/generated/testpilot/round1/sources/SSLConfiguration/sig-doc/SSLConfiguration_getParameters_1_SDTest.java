package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_SDTest {

    @Test
    public void testGetParameters() {
        // Create a fresh configuration – no parameters have been set yet.
        SSLConfiguration config = new SSLConfiguration();

        // The contract states that a non‑null default SSLParametersConfiguration
        // must be returned when none has been configured.
        SSLConfiguration.SSLParametersConfiguration defaultParams = config.getParameters();
        assertNotNull("Default parameters should never be null", defaultParams);

        // The default instance should have its fields in the default state.
        // For example, client‑auth flags are false by default.
        assertFalse("needClientAuth should be false by default", defaultParams.isNeedClientAuth());
        assertFalse("wantClientAuth should be false by default", defaultParams.isWantClientAuth());

        // Now create a custom parameters object, change a property and inject it.
        SSLConfiguration.SSLParametersConfiguration customParams = new SSLConfiguration.SSLParametersConfiguration();
        customParams.setNeedClientAuth(true);   // change a flag to a non‑default value
        config.setParameters(customParams);

        // The getter must now return the exact instance we supplied.
        SSLConfiguration.SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("getParameters should return the instance set via setParameters", customParams, retrieved);
        assertTrue("needClientAuth should reflect the value we set", retrieved.isNeedClientAuth());
    }
}
