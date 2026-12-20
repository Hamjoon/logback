package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBDTest {

    @NoAutoStart
    private static class AnnotatedClass {
        // empty
    }

    private static class UnannotatedClass {
        // empty
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Case 1: object is null -> should return false
        assertFalse("null should not be considered 'not marked'", NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // Case 2: object of a class annotated with @NoAutoStart -> should return false
        AnnotatedClass annotated = new AnnotatedClass();
        assertFalse("Annotated class should be considered marked with NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // Case 3: object of a class without the annotation -> should return true
        UnannotatedClass unannotated = new UnannotatedClass();
        assertTrue("Unannotated class should be considered not marked with NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(unannotated));
    }
}
