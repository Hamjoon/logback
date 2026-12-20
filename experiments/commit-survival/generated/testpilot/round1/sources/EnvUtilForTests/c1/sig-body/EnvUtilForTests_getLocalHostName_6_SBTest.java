package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link EnvUtilForTests#getLocalHostName()}.
 */
public class EnvUtilForTests_getLocalHostName_6_SBTest {

    @Test
    public void testGetLocalHostName() {
        // Invoke the method under test
        String actual = EnvUtilForTests.getLocalHostName();

        // The method should either return the host name or null if the host cannot be resolved.
        try {
            String expected = InetAddress.getLocalHost().getHostName();
            // When the lookup succeeds, the returned value must match the system host name.
            assertEquals("The returned host name should match InetAddress.getLocalHost().getHostName()", 
                         expected, actual);
        } catch (UnknownHostException e) {
            // When the lookup fails, the method is specified to return null.
            assertNull("When InetAddress.getLocalHost() throws UnknownHostException, the method should return null", 
                       actual);
        }

        // Additionally, ensure that a non‑null result is a non‑empty string.
        if (actual != null) {
            assertThat("Non‑null host name should not be empty", actual, Matchers.not(Matchers.isEmptyOrNullString()));
        }
    }
}
