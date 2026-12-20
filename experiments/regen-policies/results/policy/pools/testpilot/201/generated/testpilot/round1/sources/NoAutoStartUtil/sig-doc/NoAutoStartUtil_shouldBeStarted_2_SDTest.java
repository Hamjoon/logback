package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_shouldBeStarted_2_SDTest {

    @Test
    public void testShouldBeStarted() {
        // 1. Object that does NOT implement LifeCycle → should be false
        Object notLifeCycle = new Object();
        assertFalse("Non‑LifeCycle objects must not be started",
                NoAutoStartUtil.shouldBeStarted(notLifeCycle));

        // 2. LifeCycle implementation without @NoAutoStart → should be true
        LifeCycle plain = new SimpleLC();
        assertTrue("LifeCycle without @NoAutoStart must be started",
                NoAutoStartUtil.shouldBeStarted(plain));

        // 3. LifeCycle implementation WITH @NoAutoStart → should be false
        LifeCycle annotated = new AnnotatedLC();
        assertFalse("LifeCycle annotated with @NoAutoStart must NOT be started",
                NoAutoStartUtil.shouldBeStarted(annotated));

        // 4. Null argument → should be false (defensive check)
        assertFalse("null should never be started",
                NoAutoStartUtil.shouldBeStarted(null));
    }

    // Simple LifeCycle implementation without any annotation
    public static class SimpleLC implements LifeCycle {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    // LifeCycle implementation annotated with @NoAutoStart
    @NoAutoStart
    public static class AnnotatedLC implements LifeCycle {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }
}
