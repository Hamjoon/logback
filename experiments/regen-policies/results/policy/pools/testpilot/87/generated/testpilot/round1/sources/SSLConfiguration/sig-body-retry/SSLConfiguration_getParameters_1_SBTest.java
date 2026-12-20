package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLConfiguration#getParameters()}.
 */
public class SSLConfiguration_getParameters_1_SBTest {

    @Test
    public void testGetParameters() {
        // Arrange: create a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();

        // Act: retrieve the parameters for the first time
        Object firstCall = config.getParameters();

        // Assert: the returned object is not null
        assertNotNull("First call to getParameters() should not return null", firstCall);

        // Act: retrieve the parameters a second time
        Object secondCall = config.getParameters();

        // Assert: the same instance should be returned (caching behavior)
        assertSame("Subsequent calls to getParameters() should return the same instance",
                firstCall, secondCall);
    }
}
