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

    public static class PlainClass {
        // empty
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Instance of a class annotated with @NoAutoStart
        Object annotated = new AnnotatedClass();
        // Instance of a class without the annotation
        Object plain = new PlainClass();

        // The utility should return false for the annotated class
        assertFalse("Annotated class should be considered marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // The utility should return true for the non‑annotated class
        assertTrue("Plain class should be considered NOT marked with @NoAutoStart",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));
    }
}
