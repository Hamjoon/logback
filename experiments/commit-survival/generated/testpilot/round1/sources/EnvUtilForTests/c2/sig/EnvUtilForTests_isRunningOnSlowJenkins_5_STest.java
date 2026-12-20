package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link EnvUtilForTests#isRunningOnSlowJenkins()}.
 * <p>
 * The test verifies that the method is deterministic – calling it multiple
 * times yields the same result and it never throws an exception.
 */
public class EnvUtilForTests_isRunningOnSlowJenkins_5_STest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        // First invocation
        boolean firstResult = EnvUtilForTests.isRunningOnSlowJenkins();

        // Second invocation – should be identical to the first one
        boolean secondResult = EnvUtilForTests.isRunningOnSlowJenkins();

        // Verify that the method is deterministic and does not throw
        assertEquals("isRunningOnSlowJenkins() should return the same value on repeated calls",
                     firstResult, secondResult);

        // Additionally assert that the returned value is a boolean (true or false)
        assertThat("Result must be a boolean value", firstResult, Matchers.isOneOf(true, false));
    }
}
