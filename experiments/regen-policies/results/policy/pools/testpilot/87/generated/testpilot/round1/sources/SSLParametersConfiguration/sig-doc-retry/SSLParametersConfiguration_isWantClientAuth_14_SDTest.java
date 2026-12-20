package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLParametersConfiguration#isWantClientAuth()}.
 */
public class SSLParametersConfiguration_isWantClientAuth_14_SDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null (unspecified)
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // explicit true
        cfg.setWantClientAuth(Boolean.TRUE);
        assertThat("wantClientAuth set to Boolean.TRUE should be true",
                cfg.isWantClientAuth(), Matchers.is(Boolean.TRUE));

        // explicit false
        cfg.setWantClientAuth(Boolean.FALSE);
        assertThat("wantClientAuth set to Boolean.FALSE should be false",
                cfg.isWantClientAuth(), Matchers.is(Boolean.FALSE));

        // resetting to null should return to the unspecified state
        cfg.setWantClientAuth(null);
        assertNull("wantClientAuth reset to null should be null", cfg.isWantClientAuth());
    }
}
