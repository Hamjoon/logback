package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBTest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the need‑client‑auth flag is not set (null)
        assertThat(cfg.isNeedClientAuth(), Matchers.nullValue());

        // Configure the flag using the public setter that accepts a String
        cfg.setNeedClientAuth("true");
        assertThat(cfg.isNeedClientAuth(), Matchers.is(Boolean.TRUE));

        // Change the flag to false and verify the getter reflects the change
        cfg.setNeedClientAuth("false");
        assertThat(cfg.isNeedClientAuth(), Matchers.is(Boolean.FALSE));
    }
}
