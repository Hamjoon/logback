package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SDTest {

    // Class **without** the @NoAutoStart annotation
    public static class NotAnnotatedClass {
        // empty
    }

    // Class **with** the @NoAutoStart annotation
    @NoAutoStart
    public static class AnnotatedClass {
        // empty
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Instance of a class that is NOT annotated → should return true
        Object notAnnotated = new NotAnnotatedClass();
        assertTrue("Expected true for class not marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(notAnnotated));

        // Instance of a class that IS annotated → should return false
        Object annotated = new AnnotatedClass();
        assertFalse("Expected false for class marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));
    }
}
