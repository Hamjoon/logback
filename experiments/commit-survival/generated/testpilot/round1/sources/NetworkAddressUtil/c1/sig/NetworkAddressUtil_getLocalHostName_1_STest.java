package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.UnknownHostException;
import java.net.SocketException;

/**
 * Test class for {@link NetworkAddressUtil#getLocalHostName()}.
 */
public class NetworkAddressUtil_getLocalHostName_1_STest {

    @Test
    public void testGetLocalHostName() {
        try {
            String hostName = NetworkAddressUtil.getLocalHostName();

            // The method should never return null.
            assertNotNull("Host name must not be null", hostName);

            // The host name should be a non‑empty string.
            assertThat("Host name must not be empty", hostName,
                    Matchers.not(Matchers.isEmptyOrNullString()));

            // Basic sanity check: host name should not contain whitespace only.
            assertThat("Host name should contain at least one non‑whitespace character",
                    hostName.trim().length(), Matchers.greaterThan(0));

        } catch (UnknownHostException | SocketException e) {
            fail("Unexpected exception while obtaining local host name: " + e);
        }
    }
}
