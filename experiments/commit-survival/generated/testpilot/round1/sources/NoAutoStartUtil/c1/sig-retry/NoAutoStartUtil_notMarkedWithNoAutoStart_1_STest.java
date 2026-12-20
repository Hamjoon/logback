package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_STest {

    @NoAutoStart
    private static class AnnotatedClass {
        // empty
    }

    private static class PlainClass {
        // empty
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Instance whose class is annotated with @NoAutoStart
        Object annotated = new AnnotatedClass();
        // Instance whose class is NOT annotated
        Object plain = new PlainClass();

        // The util should return false for the annotated instance
        assertFalse("Annotated class should be considered marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // The util should return true for the plain instance
        assertTrue("Plain class should be considered NOT marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));

        // Null handling – a null reference cannot be annotated, so it should be treated as not marked
        assertTrue("null should be treated as not marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }
}
