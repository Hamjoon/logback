package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// Annotation that marks a component as not to be auto‑started.
import ch.qos.logback.core.joran.spi.NoAutoStart;

/**
 * Tests for {@link NoAutoStartUtil#shouldBeStarted(Object)}.
 */
public class NoAutoStartUtil_shouldBeStarted_2_SDTest {

    // A simple LifeCycle implementation without the @NoAutoStart annotation.
    private static class SimpleLifeCycle implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    // Same as above but explicitly marked with @NoAutoStart.
    @NoAutoStart
    private static class AnnotatedLifeCycle implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    @Test
    public void testShouldBeStarted() {
        // 1. Object that does NOT implement LifeCycle → should NOT be started.
        Object plainObject = new Object();
        assertFalse("Non‑LifeCycle objects must not be started",
                NoAutoStartUtil.shouldBeStarted(plainObject));

        // 2. LifeCycle implementation without @NoAutoStart → should be started.
        LifeCycle lcWithoutAnno = new SimpleLifeCycle();
        assertTrue("LifeCycle without @NoAutoStart must be started",
                NoAutoStartUtil.shouldBeStarted(lcWithoutAnno));

        // 3. LifeCycle implementation WITH @NoAutoStart → should NOT be started.
        LifeCycle lcWithAnno = new AnnotatedLifeCycle();
        assertFalse("LifeCycle annotated with @NoAutoStart must not be started",
                NoAutoStartUtil.shouldBeStarted(lcWithAnno));

        // 4. Mockito mock of LifeCycle (no annotation) → should be started.
        LifeCycle mockLc = Mockito.mock(LifeCycle.class);
        assertTrue("Mockito mock of LifeCycle must be started",
                NoAutoStartUtil.shouldBeStarted(mockLc));
    }
}
