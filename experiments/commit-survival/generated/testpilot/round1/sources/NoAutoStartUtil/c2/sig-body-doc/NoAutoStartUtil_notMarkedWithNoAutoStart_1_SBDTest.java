package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBDTest {

    // Class *without* the @NoAutoStart annotation
    static class NonAnnotatedClass {
    }

    // Class *with* the @NoAutoStart annotation
    @NoAutoStart
    static class AnnotatedClass {
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // null argument should return false
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // instance of a class that is NOT annotated should return true
        Object nonAnnotated = new NonAnnotatedClass();
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(nonAnnotated));

        // instance of a class that IS annotated should return false
        Object annotated = new AnnotatedClass();
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));
    }
}
