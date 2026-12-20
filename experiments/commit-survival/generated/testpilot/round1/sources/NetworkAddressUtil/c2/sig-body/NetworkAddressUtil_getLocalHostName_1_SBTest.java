package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;

public class NetworkAddressUtil_getLocalHostName_1_SBTest {

    @Test
    public void testGetLocalHostName() throws UnknownHostException, SocketException {
        // Expected value when the system can resolve its own host name
        String expected = InetAddress.getLocalHost().getHostName();

        // Actual value from the utility method under test
        String actual = NetworkAddressUtil.getLocalHostName();

        // Verify that the method returns a non‑null, non‑empty string
        assertThat(actual, Matchers.notNullValue());
        assertThat(actual, Matchers.not(Matchers.isEmptyOrNullString()));

        // Verify that the returned host name matches the one obtained directly from InetAddress
        assertThat(actual, Matchers.equalTo(expected));
    }
}
