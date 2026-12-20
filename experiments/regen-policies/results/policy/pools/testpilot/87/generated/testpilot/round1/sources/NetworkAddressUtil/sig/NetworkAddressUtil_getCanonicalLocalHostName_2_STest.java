package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
 */
public class NetworkAddressUtil_getCanonicalLocalHostName_2_STest {

    @Test
    public void testGetCanonicalLocalHostName() throws Exception {
        // First invocation – should return a non‑null, non‑empty host name
        String first = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Host name must not be null", first);
        assertThat("Host name must not be empty or null", first,
                Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat("Host name should not be the fallback value UNKNOWN_HOST", first,
                Matchers.not(Matchers.equalTo("UNKNOWN_HOST")));
        assertThat("Host name should not be the generic localhost identifier", first,
                Matchers.not(Matchers.equalTo("localhost")));

        // Second invocation – should return the same cached value
        String second = NetworkAddressUtil.getCanonicalLocalHostName();
        assertEquals("Subsequent calls must return the same host name", first, second);
        assertSame("Subsequent calls should return the cached string instance", first, second);
    }
}
