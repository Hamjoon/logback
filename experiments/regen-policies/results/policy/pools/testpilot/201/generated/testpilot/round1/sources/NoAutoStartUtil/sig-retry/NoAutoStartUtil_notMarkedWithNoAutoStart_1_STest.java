package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_STest {

    // A LifeCycle implementation without the @NoAutoStart annotation.
    public static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // A LifeCycle implementation that is explicitly marked with @NoAutoStart.
    @NoAutoStart
    public static class NoAutoStartLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // A plain object that does not implement LifeCycle.
    public static class PlainObject { }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // Object not implementing LifeCycle – should be considered "marked" (method returns false)
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new PlainObject()));

        // LifeCycle without @NoAutoStart – should be considered "not marked"
        assertTrue(NoAutoStartUtil.notMarkedWithNoAutoStart(new SimpleLifeCycle()));

        // LifeCycle with @NoAutoStart – should be considered "marked", thus method returns false
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(new NoAutoStartLifeCycle()));

        // Null argument – contract treats null as "marked" (method returns false)
        assertFalse(NoAutoStartUtil.notMarkedWithNoAutoStart(null));
    }
}
