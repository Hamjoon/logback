package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class EnvUtilForTests_isLocalHostNameInList_7_STest {

    @Test
    public void testIsLocalHostNameInList() throws UnknownHostException {
        // Obtain the actual local host name for a reliable positive match.
        String localHostName = InetAddress.getLocalHost().getHostName();

        // Positive case: the list contains the exact local host name.
        assertTrue(
                "The method should return true when the local host name is present in the list.",
                EnvUtilForTests.isLocalHostNameInList(new String[]{localHostName})
        );

        // Negative case: the list does not contain the local host name.
        assertFalse(
                "The method should return false when the local host name is absent from the list.",
                EnvUtilForTests.isLocalHostNameInList(new String[]{"some.unrelated.host"})
        );

        // Edge case: null array – the current implementation throws NPE,
        // so we assert that this exception is indeed thrown.
        assertThrows(
                "The method is expected to throw NullPointerException when supplied with a null array.",
                NullPointerException.class,
                () -> EnvUtilForTests.isLocalHostNameInList(null)
        );

        // Edge case: empty array should return false.
        assertFalse(
                "The method should return false when the supplied array is empty.",
                EnvUtilForTests.isLocalHostNameInList(new String[]{})
        );
    }
}
