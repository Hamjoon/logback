package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_STest {

    // A class that is explicitly marked with @NoAutoStart
    @NoAutoStart
    private static class AnnotatedClass {
    }

    // A class that has no @NoAutoStart annotation
    private static class NonAnnotatedClass {
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Instance of a class annotated with @NoAutoStart should return false
        Object annotated = new AnnotatedClass();
        assertFalse("Objects annotated with @NoAutoStart must be reported as marked",
                NoAutoStartUtil.notMarkedWithNoAutoStart(annotated));

        // Instance of a class without the annotation should return true
        Object nonAnnotated = new NonAnnotatedClass();
        assertTrue("Objects without @NoAutoStart must be reported as not marked",
                NoAutoStartUtil.notMarkedWithNoAutoStart(nonAnnotated));
    }
}
