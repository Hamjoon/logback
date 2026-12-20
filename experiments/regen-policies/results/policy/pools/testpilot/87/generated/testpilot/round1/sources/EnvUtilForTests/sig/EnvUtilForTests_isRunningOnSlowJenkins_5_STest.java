package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_STest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        // The expected value is derived from the same environment variable that the
        // implementation uses. This makes the test robust regardless of the CI
        // environment in which it runs.
        String env = System.getenv("SLOW_JENKINS");
        boolean expected = env != null && env.equalsIgnoreCase("true");
        boolean actual = EnvUtilForTests.isRunningOnSlowJenkins();
        assertEquals("EnvUtilForTests.isRunningOnSlowJenkins() should reflect the SLOW_JENKINS env variable",
                     expected, actual);
    }
}
