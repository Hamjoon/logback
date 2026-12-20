package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtilForTests_getLocalHostName_6_STest {

    @Test
    public void testGetLocalHostName() {
        // Exercise the method under test
        String hostName = EnvUtilForTests.getLocalHostName();

        // Verify that a non‑null, non‑empty string is returned
        assertNotNull("Host name should not be null", hostName);
        assertThat("Host name should not be empty", hostName, Matchers.not(Matchers.isEmptyOrNullString()));

        // Verify that the returned value looks like a valid host name (letters, digits, hyphens, dots)
        assertThat("Host name should match a simple hostname pattern",
                hostName, Matchers.matchesPattern("^[a-zA-Z0-9.-]+$"));
    }
}
