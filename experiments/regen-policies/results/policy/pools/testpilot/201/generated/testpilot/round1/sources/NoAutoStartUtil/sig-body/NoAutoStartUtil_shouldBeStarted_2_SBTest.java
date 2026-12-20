package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NoAutoStartUtil#shouldBeStarted(Object)}.
 */
public class NoAutoStartUtil_shouldBeStarted_2_SBTest {

    // Simple LifeCycle implementation without the @NoAutoStart annotation.
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // LifeCycle implementation annotated with @NoAutoStart – should NOT be started automatically.
    @NoAutoStart
    public static class AnnotatedLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testShouldBeStarted() {
        // 1. Plain LifeCycle – should be started.
        SimpleLifeCycle plain = new SimpleLifeCycle();
        assertTrue("Plain LifeCycle should be started", NoAutoStartUtil.shouldBeStarted(plain));

        // 2. Annotated LifeCycle – should NOT be started.
        AnnotatedLifeCycle annotated = new AnnotatedLifeCycle();
        assertFalse("Annotated LifeCycle should NOT be started", NoAutoStartUtil.shouldBeStarted(annotated));

        // 3. Non‑LifeCycle object – should NOT be started.
        Object nonLifeCycle = new Object();
        assertFalse("Non‑LifeCycle object should NOT be started", NoAutoStartUtil.shouldBeStarted(nonLifeCycle));

        // 4. Mockito mock of LifeCycle (no annotation) – should be started.
        LifeCycle mockLifeCycle = Mockito.mock(LifeCycle.class);
        assertTrue("Mockito mock LifeCycle should be started", NoAutoStartUtil.shouldBeStarted(mockLifeCycle));
    }
}
