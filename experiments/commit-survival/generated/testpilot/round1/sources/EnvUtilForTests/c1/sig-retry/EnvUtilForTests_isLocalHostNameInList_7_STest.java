package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;

import java.net.InetAddress;

import static org.junit.Assert.*;

public class EnvUtilForTests_isLocalHostNameInList_7_STest {

    @Test
    public void testIsLocalHostNameInList() throws Exception {
        // obtain the real local host name for the current JVM
        String localHostName = InetAddress.getLocalHost().getHostName();

        // 1. Exact match should succeed
        assertTrue("Exact host name should be found",
                EnvUtilForTests.isLocalHostNameInList(new String[]{localHostName}));

        // 2. Case‑insensitive match should also succeed (implementation uses equalsIgnoreCase)
        assertTrue("Host name comparison should be case‑insensitive",
                EnvUtilForTests.isLocalHostNameInList(new String[]{localHostName.toUpperCase()}));

        // 3. A list that does not contain the host name should return false
        assertFalse("Non‑matching host list should return false",
                EnvUtilForTests.isLocalHostNameInList(new String[]{"some.other.host"}));

        // 4. Empty array should be handled gracefully and return false
        assertFalse("Empty host list should return false",
                EnvUtilForTests.isLocalHostNameInList(new String[0]));

        // 5. List with other entries but containing the correct host name should still succeed
        assertTrue("List containing other values and the correct host name should return true",
                EnvUtilForTests.isLocalHostNameInList(new String[]{"foo.bar", localHostName}));
    }
}
