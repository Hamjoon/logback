package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtilForTests_getLocalHostName_6_SBTest {

    @Test
    public void testGetLocalHostName() {
        // Invoke the method under test.
        String hostName = EnvUtilForTests.getLocalHostName();

        // The method should never throw an exception. It either returns a non‑empty
        // host name string or null (when an UnknownHostException occurs).
        if (hostName != null) {
            // When a host name is returned it must be a non‑empty string.
            assertThat("Host name should not be empty", hostName,
                    Matchers.not(Matchers.isEmptyOrNullString()));
        } else {
            // In environments where the local host cannot be resolved the method
            // is specified to return null. Accept this outcome.
            assertNull("Host name is expected to be null when resolution fails", hostName);
        }
    }
}
