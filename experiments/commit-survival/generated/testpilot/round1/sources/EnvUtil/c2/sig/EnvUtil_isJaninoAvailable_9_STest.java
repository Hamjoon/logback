package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtil_isJaninoAvailable_9_STest {

    @Test
    public void testIsJaninoAvailable() {
        // The method should return true when Janino is present on the classpath.
        // Logback depends on Janino, so in a typical test environment it is expected to be available.
        boolean available = EnvUtil.isJaninoAvailable();
        assertThat("Janino should be available on the classpath", available, Matchers.is(true));
    }
}
