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

        // Positive case: the host name is included in the list (case‑sensitive and case‑insensitive).
        String[] listContainingHost = new String[] {
                "some.other.host",
                localHostName,               // exact match
                localHostName.toUpperCase() // upper‑case variant (if method is case‑insensitive it should still match)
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

        // Edge case: null or empty array should safely return false.
        assertFalse("Null array should return false",
                EnvUtilForTests.isLocalHostNameInList(null));
        assertFalse("Empty array should return false",
                EnvUtilForTests.isLocalHostNameInList(new String[0]));
    }
}
