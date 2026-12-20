package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBDTest {

    // A class *without* the @NoAutoStart annotation
    private static class PlainClass {
    }

    // A class *with* the @NoAutoStart annotation
    @NoAutoStart
    private static class AnnotatedClass {
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // null should yield false
        assertFalse("null argument must return false", NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // instance of a class without the annotation should yield true
        PlainClass plain = new PlainClass();
        assertTrue("PlainClass is not annotated, should return true",
                NoAutoStartUtil.notMarkedWithNoAutoStart(plain));

        // instance of a class with the annotation should yield false
        AnnotatedClass annotated = new AnnotatedClass();
        assertFalse("AnnotatedClass is annotated, should return false",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));
    }
}
