// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_STest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        // The method should return a boolean value without throwing an exception.
        boolean firstResult = EnvUtilForTests.isRunningOnSlowJenkins();

        // Verify that the result is a legitimate boolean (true or false).
        assertThat(firstResult, anyOf(is(true), is(false)));

        // Call the method a second time to ensure deterministic behaviour for the same JVM state.
        boolean secondResult = EnvUtilForTests.isRunningOnSlowJenkins();
        assertEquals("Method should be deterministic for the same JVM state", firstResult, secondResult);
    }
}
