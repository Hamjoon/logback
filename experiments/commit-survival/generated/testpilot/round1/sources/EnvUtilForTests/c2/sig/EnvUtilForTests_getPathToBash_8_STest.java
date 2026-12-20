package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtilForTests_getPathToBash_8_STest {

    @Test
    public void testGetPathToBash() {
        // Exercise the method under test
        String bashPath = EnvUtilForTests.getPathToBash();

        // Basic sanity checks – the method should never return null or an empty string
        assertNotNull("The path to bash should not be null", bashPath);
        assertFalse("The path to bash should not be empty", bashPath.isEmpty());

        // The returned path should contain the word "bash" (case‑insensitive)
        assertThat("The path should contain 'bash'", bashPath.toLowerCase(), Matchers.containsString("bash"));
    }
}
