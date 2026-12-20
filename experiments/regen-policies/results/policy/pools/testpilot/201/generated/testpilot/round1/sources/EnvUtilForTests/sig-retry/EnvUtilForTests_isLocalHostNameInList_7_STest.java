package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link EnvUtilForTests#isLocalHostNameInList(String[])}.
 * The test obtains the actual host name of the machine on which the test runs
 * and verifies that the method returns {@code true} when the host name is present
 * in the supplied array and {@code false} when it is not.
 */
public class EnvUtilForTests_isLocalHostNameInList_7_STest {

    @Test
    public void testIsLocalHostNameInList() throws UnknownHostException {
        // Obtain the real host name of the current JVM.
        String localHostName = InetAddress.getLocalHost().getHostName();

        // Positive case: the host name is included in the list (exact match only).
        String[] listContainingHost = new String[] {
                "some.other.host",
                localHostName               // exact match
        };
        assertTrue("Expected true when the local host name is present in the list",
                EnvUtilForTests.isLocalHostNameInList(listContainingHost));

        // Negative case: the host name is NOT present in the list.
        String[] listWithoutHost = new String[] {
                "some.other.host",
                "another.host",
                "localhost" // common placeholder, but not the actual host name
        };
        assertFalse("Expected false when the local host name is absent from the list",
                EnvUtilForTests.isLocalHostNameInList(listWithoutHost));

        // Edge case: empty array should safely return false.
        assertFalse("Empty array should return false",
                EnvUtilForTests.isLocalHostNameInList(new String[0]));
    }
}
