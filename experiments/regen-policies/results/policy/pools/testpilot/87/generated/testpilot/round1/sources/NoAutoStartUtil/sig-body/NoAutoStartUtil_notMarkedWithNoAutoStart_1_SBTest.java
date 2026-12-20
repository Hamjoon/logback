package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_SBTest {

    // A class annotated with @NoAutoStart
    @NoAutoStart
    static class AnnotatedClass {
    }

    // A class without the annotation
    static class NonAnnotatedClass {
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // null should be treated as not eligible for auto‑start → false
        assertThat(NoAutoStartUtil.notMarkedWithNoAutoStart(null), is(false));

        // instance of a class annotated with @NoAutoStart → false
        assertThat(NoAutoStartUtil.notMarkedWithNoAutoStart(new AnnotatedClass()), is(false));

        // instance of a class without the annotation → true
        assertThat(NoAutoStartUtil.notMarkedWithNoAutoStart(new NonAnnotatedClass()), is(true));
    }
}
