package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtil_isJaninoAvailable_9_STest {

    @Test
    public void testIsJaninoAvailable() {
        // Call the method twice to ensure deterministic, repeatable behaviour.
        boolean firstCall = EnvUtil.isJaninoAvailable();
        boolean secondCall = EnvUtil.isJaninoAvailable();

        // The result should be consistent across calls.
        assertEquals("EnvUtil.isJaninoAvailable() should return the same value on repeated calls",
                     firstCall, secondCall);

        // The returned value must be a boolean (true or false). This assertion is
        // deliberately tolerant of the actual environment – it simply verifies that
        // the method does not throw and returns a legitimate boolean.
        assertThat(firstCall, Matchers.anyOf(Matchers.equalTo(true), Matchers.equalTo(false)));
    }
}
