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

        // explicit true (case‑insensitive)
        cfg.setWantClientAuth("TrUe");
        assertThat("wantClientAuth set to \"TrUe\" should be true",
                cfg.isWantClientAuth(), Matchers.is(Boolean.TRUE));

        // explicit false (case‑insensitive)
        cfg.setWantClientAuth("fAlSe");
        assertThat("wantClientAuth set to \"fAlSe\" should be false",
                cfg.isWantClientAuth(), Matchers.is(Boolean.FALSE));

        // empty string should be interpreted as false by OptionHelper
        cfg.setWantClientAuth("");
        assertThat("Empty wantClientAuth should be false",
                cfg.isWantClientAuth(), Matchers.is(Boolean.FALSE));
    }
}
