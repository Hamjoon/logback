package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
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
        // Case 1: null argument should return false
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // Case 2: object whose class is annotated with @NoAutoStart should return false
        Object annotated = new AnnotatedClass();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // Case 3: object whose class is NOT annotated should return true
        Object plain = new PlainClass();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }
}
