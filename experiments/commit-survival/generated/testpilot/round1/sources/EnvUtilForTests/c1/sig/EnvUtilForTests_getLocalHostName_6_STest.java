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

        // Verify that a non‑null, non‑empty value is returned
        assertNotNull("Host name should not be null", hostName);
        assertFalse("Host name should not be empty or whitespace only", hostName.trim().isEmpty());

        // Verify that the host name does not contain illegal whitespace characters
        assertThat("Host name should not contain spaces", hostName, Matchers.not(Matchers.containsString(" ")));
    }
}
