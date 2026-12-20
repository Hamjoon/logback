package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 * The class does not expose a getter for the {@code wantClientAuth} property,
 * therefore the test verifies the effect on an {@link SSLParameters} instance
 * after the configuration is applied via {@link SSLParametersConfiguration#configure(SSLParameters)}.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SBTest {

    @Test
    public void testSetWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default behaviour – no explicit setting, SSLParameters default is false
        SSLParameters sslParams = new SSLParameters();
        config.configure(sslParams);
        assertFalse("Default wantClientAuth should be false", sslParams.getWantClientAuth());

        // 2. Set to TRUE and verify that the SSLParameters reflects it
        config.setWantClientAuth(Boolean.TRUE);
        sslParams = new SSLParameters();
        config.configure(sslParams);
        assertTrue("wantClientAuth should be true after setting TRUE", sslParams.getWantClientAuth());

        // 3. Set to FALSE and verify that the SSLParameters reflects it
        config.setWantClientAuth(Boolean.FALSE);
        sslParams = new SSLParameters();
        config.configure(sslParams);
        assertFalse("wantClientAuth should be false after setting FALSE", sslParams.getWantClientAuth());

        // 4. Reset to null – the configuration should no longer override the default,
        //    which means SSLParameters should retain its default value (false)
        config.setWantClientAuth(null);
        sslParams = new SSLParameters();
        config.configure(sslParams);
        assertFalse("wantClientAuth should be false after setting null", sslParams.getWantClientAuth());
    }
}
