package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;

import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBTest {

    @NoAutoStart
    private static class AnnotatedClass {
        // empty
    }

    private static class PlainClass {
        // empty
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // null should be treated as “marked” (i.e. return false)
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // instance of a class annotated with @NoAutoStart should return false
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new AnnotatedClass()));

        // instance of a class without the annotation should return true
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainClass()));
    }
}
