package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBTest {

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // null argument should return false
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // object of a class without @NoAutoStart should return true
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainClass()));

        // object of a class annotated with @NoAutoStart should return false
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new AnnotatedClass()));
    }

    // Simple class without the NoAutoStart annotation
    static class PlainClass {
    }

    // Class annotated with NoAutoStart
    @NoAutoStart
    static class AnnotatedClass {
    }
}
