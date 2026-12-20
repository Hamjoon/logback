package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SDTest {

    @NoAutoStart
    public static class AnnotatedClass {
        // empty
    }

    public static class NonAnnotatedClass {
        // empty
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Instance whose class is annotated with @NoAutoStart
        Object annotated = new AnnotatedClass();
        // Instance whose class is NOT annotated
        Object nonAnnotated = new NonAnnotatedClass();

        // The utility should return false for annotated classes
        assertFalse("Annotated class should be reported as marked with NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // The utility should return true for non‑annotated classes
        assertTrue("Non‑annotated class should be reported as not marked with NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(nonAnnotated));

        // Null handling – the method is expected to treat null as not marked
        assertTrue("null should be treated as not marked with NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }
}
