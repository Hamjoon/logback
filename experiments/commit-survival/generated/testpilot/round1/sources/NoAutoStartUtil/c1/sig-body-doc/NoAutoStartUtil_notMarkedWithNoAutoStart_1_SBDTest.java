package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBDTest {

    // Dummy class *without* the @NoAutoStart annotation
    static class PlainClass {
    }

    // Dummy class *with* the @NoAutoStart annotation
    @NoAutoStart
    static class AnnotatedClass {
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Instance of a class that is NOT annotated → should return true
        Object plain = new PlainClass();
        assertTrue("Expected true for class not marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));

        // Instance of a class that IS annotated → should return false
        Object annotated = new AnnotatedClass();
        assertFalse("Expected false for class marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // Null argument → should return false according to implementation
        assertFalse("Expected false for null argument",
                NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }
}
