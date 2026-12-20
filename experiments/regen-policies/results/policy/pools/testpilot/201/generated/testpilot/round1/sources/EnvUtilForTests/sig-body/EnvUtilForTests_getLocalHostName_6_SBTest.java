package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTests_getLocalHostName_6_SBTest {

    @Test
    public void testGetLocalHostName() {
        // Exercise the method under test
        String hostName = EnvUtilForTests.getLocalHostName();

        // The method may return null (if an UnknownHostException occurs) or a non‑empty string.
        // Verify that the result conforms to one of these expectations.
        assertThat("Host name should be null or a non‑empty string",
                hostName,
                anyOf(nullValue(String.class), not(isEmptyOrNullString())));
    }
}
