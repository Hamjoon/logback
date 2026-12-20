package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.testUtil.EnvUtilForTests
// static public boolean isLinux()
public class EnvUtilForTests_isLinux_4_STest {

    @Test
    public void testIsLinux() {
        // Determine the expected result based on the current OS name
        String osName = System.getProperty("os.name");
        boolean expected = osName != null && osName.toLowerCase().contains("linux");

        // Invoke the method under test
        boolean actual = EnvUtilForTests.isLinux();

        // Verify that the method returns the expected value
        assertThat(actual, Matchers.is(expected));
    }
}
