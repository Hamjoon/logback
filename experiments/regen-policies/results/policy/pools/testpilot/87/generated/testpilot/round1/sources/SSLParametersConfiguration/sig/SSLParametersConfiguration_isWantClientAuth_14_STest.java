package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true using a typical string
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false using a typical string
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isWantClientAuth());

        // verify case‑insensitivity (OptionHelper.toBoolean is case‑insensitive)
        cfg.setWantClientAuth("TrUe");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"TrUe\"",
                Boolean.TRUE, cfg.isWantClientAuth());
    }
}
