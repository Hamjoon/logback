package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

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
        SSLParameters sslParamsTrue = new SSLParameters();
        // Apply the configuration to a real SSLParameters instance
        config.applyTo(sslParamsTrue);

        // Assert 1: the SSLParameters should now require client authentication
        assertTrue("SSLParameters should have needClientAuth == true after setting Boolean.TRUE",
                sslParamsTrue.getNeedClientAuth());

        // Act 2: set needClientAuth to null (meaning “do not override”)
        config.setNeedClientAuth(null);
        SSLParameters sslParamsNull = new SSLParameters();
        // Apply the same configuration again – the null value must not change the default
        config.applyTo(sslParamsNull);

        // Assert 2: the default for needClientAuth is false, and it should remain false
        assertFalse("SSLParameters should retain default needClientAuth == false when setNeedClientAuth(null) is called",
                sslParamsNull.getNeedClientAuth());
    }
}
