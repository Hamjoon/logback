package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtil_isJDK5_3_SBTest {

    @Test
    public void testIsJDK5() {
        // The current runtime is at least JDK 5, therefore the method must return true.
        boolean result = EnvUtil.isJDK5();

        // Classic JUnit assertion
        assertTrue("EnvUtil.isJDK5() should be true on JDK 5 or higher", result);

        // Hamcrest matcher assertion
        assertThat("EnvUtil.isJDK5() should be true on JDK 5 or higher", result, Matchers.is(true));
    }
}
