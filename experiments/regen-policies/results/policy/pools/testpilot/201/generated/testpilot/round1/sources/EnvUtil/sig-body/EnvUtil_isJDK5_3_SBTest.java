package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_isJDK5_3_SBTest {

    @Test
    public void testIsJDK5() {
        // EnvUtil.isJDK5() should return true on any JDK version 5 or higher.
        // The test environment (JDK 8+ at the time of execution) satisfies this condition.
        boolean result = EnvUtil.isJDK5();
        // Verify the result is true.
        assertTrue("EnvUtil.isJDK5() should be true on JDK 5 or newer", result);
        // Additionally, demonstrate Hamcrest usage as the imports are present.
        assertThat("Hamcrest check for true", result, Matchers.is(true));
    }
}
