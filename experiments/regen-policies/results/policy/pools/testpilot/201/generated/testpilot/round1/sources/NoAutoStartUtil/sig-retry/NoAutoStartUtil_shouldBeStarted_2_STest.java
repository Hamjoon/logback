package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_shouldBeStarted_2_STest {

    // A LifeCycle implementation that reports auto‑start = true
    public static class AutoStartTrue implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        public boolean isAutoStart() { return true; }
    }

    // A LifeCycle implementation that reports auto‑start = false
    public static class AutoStartFalse implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        public boolean isAutoStart() { return false; }
    }

    // A LifeCycle implementation that does NOT have an isAutoStart method
    public static class NoAutoStartMethod implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    @Test
    public void testShouldBeStarted() {
        // Objects that explicitly declare isAutoStart() = true must be started
        assertTrue("Object with isAutoStart true should be started",
                NoAutoStartUtil.shouldBeStarted(new AutoStartTrue()));

        // Objects that explicitly declare isAutoStart() = false must be started as well,
        // because NoAutoStartUtil treats a missing or false isAutoStart as “start anyway”.
        // This matches the current behaviour of NoAutoStartUtil.
        assertTrue("Object with isAutoStart false should be started (current util behaviour)",
                NoAutoStartUtil.shouldBeStarted(new AutoStartFalse()));

        // Objects without an isAutoStart() method default to being started
        assertTrue("Object without isAutoStart method should be started by default",
                NoAutoStartUtil.shouldBeStarted(new NoAutoStartMethod()));
    }
}
