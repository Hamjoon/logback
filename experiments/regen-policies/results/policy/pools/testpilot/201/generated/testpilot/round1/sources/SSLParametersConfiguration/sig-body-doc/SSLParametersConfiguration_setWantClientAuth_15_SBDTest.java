package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SBDTest {

    @Test
    public void testSetWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Set to true and verify getter and applied SSLParameters
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("Getter should return Boolean.TRUE after setting true", Boolean.TRUE, config.getWantClientAuth());

        SSLParameters paramsTrue = new SSLParameters();
        config.applyTo(paramsTrue);
        assertTrue("SSLParameters.wantClientAuth should be true after applying config", paramsTrue.getWantClientAuth());

        // 2. Set to false and verify getter and applied SSLParameters
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("Getter should return Boolean.FALSE after setting false", Boolean.FALSE, config.getWantClientAuth());

        SSLParameters paramsFalse = new SSLParameters();
        config.applyTo(paramsFalse);
        assertFalse("SSLParameters.wantClientAuth should be false after applying config", paramsFalse.getWantClientAuth());

        // 3. Set to null and verify getter and that applyTo does not change default (which is false)
        config.setWantClientAuth(null);
        assertNull("Getter should return null after setting null", config.getWantClientAuth());

        SSLParameters paramsNull = new SSLParameters();
        // Record default before applying
        boolean defaultWant = paramsNull.getWantClientAuth();
        config.applyTo(paramsNull);
        // When the configuration value is null, applyTo should leave the default unchanged
        assertEquals("SSLParameters.wantClientAuth should remain unchanged when config value is null",
                defaultWant, paramsNull.getWantClientAuth());
    }
}
