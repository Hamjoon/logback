package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_SDTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // Create an instance because safelyGetLocalHostName() is not static
        NetworkAddressUtil util = new NetworkAddressUtil();
        String hostName = util.safelyGetLocalHostName();

        // The method must never return {@code null}
        assertNotNull("Host name must not be null", hostName);

        // It should either return a valid host name (simple pattern) or the fallback constant NA
        assertThat("Host name should be a valid identifier or NA",
                hostName,
                Matchers.anyOf(
                        Matchers.equalTo(CoreConstants.NA),
                        Matchers.matchesPattern("^[\\w.-]+$")   // simple hostname pattern
                ));
    }
}
