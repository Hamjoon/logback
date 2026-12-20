package ch.qos.logback.core.util;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;

/**
 * Test for {@link NetworkAddressUtil#getLocalHostName()}.
 */
public class NetworkAddressUtil_getLocalHostName_1_STest {

    @Test
    public void testGetLocalHostName() throws UnknownHostException, SocketException {
        // Exercise the method under test
        String hostName = NetworkAddressUtil.getLocalHostName();

        // Basic sanity checks – the method must never return null or an empty string
        assertNotNull("Host name should not be null", hostName);
        assertFalse("Host name should not be empty or whitespace only", hostName.trim().isEmpty());

        // The expected value is whatever the JVM reports as the local host name.
        // In some environments the fallback may return "localhost" or "127.0.0.1",
        // so we accept any of those possibilities.
        String expected = InetAddress.getLocalHost().getHostName();

        assertThat("Host name should match the JVM's view or a reasonable fallback",
                hostName,
                Matchers.anyOf(
                        Matchers.equalTo(expected),
                        Matchers.equalTo("localhost"),
                        Matchers.equalTo("127.0.0.1")
                ));
    }
}
