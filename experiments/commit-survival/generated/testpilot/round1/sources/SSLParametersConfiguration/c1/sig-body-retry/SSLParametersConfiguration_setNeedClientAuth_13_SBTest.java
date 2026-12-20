package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_SBTest {

    @Test
    public void testSetNeedClientAuth() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act 1: set needClientAuth to true
        config.setNeedClientAuth(Boolean.TRUE);

        // Assert 1: the internal state should reflect the value we set
        assertEquals("needClientAuth should be Boolean.TRUE after setting it",
                Boolean.TRUE, config.getNeedClientAuth());

        // Act 2: set needClientAuth to null (meaning “do not override”)
        config.setNeedClientAuth(null);

        // Assert 2: the internal state should now be null
        assertNull("needClientAuth should be null after setting it to null",
                config.getNeedClientAuth());
    }
}
