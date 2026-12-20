package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link EnvUtilForTests#isLocalHostNameInList(String[])}.
 * The test verifies that the method returns {@code true} when the
 * current host name is present in the supplied list and {@code false}
 * when it is not.
 */
public class EnvUtilForTests_isLocalHostNameInList_7_STest {

    @Test
    public void testIsLocalHostNameInList() throws UnknownHostException {
        // Obtain the actual host name of the machine running the test.
        String localHostName = InetAddress.getLocalHost().getHostName();

        // Case 1: the host name is present in the list → should return true.
        String[] listContainingHost = new String[] { "foo.example.com", localHostName, "bar.example.org" };
        boolean resultWhenPresent = EnvUtilForTests.isLocalHostNameInList(listContainingHost);
        assertThat("Method should return true when the local host name is in the list", resultWhenPresent, is(true));

        // Case 2: the host name is absent from the list → should return false.
        String[] listWithoutHost = new String[] { "foo.example.com", "bar.example.org", "baz.example.net" };
        boolean resultWhenAbsent = EnvUtilForTests.isLocalHostNameInList(listWithoutHost);
        assertThat("Method should return false when the local host name is not in the list", resultWhenAbsent, is(false));
    }
}
