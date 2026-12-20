package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_SBTest {

    @Test
    public void testGetParameters() {
        // Arrange: create a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();

        // Act: invoke getParameters for the first time
        SSLParametersConfiguration firstCall = config.getParameters();

        // Assert: the returned object should not be null
        assertNotNull("First call to getParameters() should return a non‑null SSLParametersConfiguration", firstCall);

        // Act: invoke getParameters a second time
        SSLParametersConfiguration secondCall = config.getParameters();

        // Assert: the same instance should be returned on subsequent calls (lazy initialization)
        assertSame("Subsequent calls to getParameters() should return the same instance", firstCall, secondCall);
    }
}
