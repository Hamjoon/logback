package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class NoAutoStartUtil_notMarkedWithNoAutoStart_1_STest {

    // A LifeCycle implementation **without** the @NoAutoStart annotation.
    public static class Unmarked implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // A LifeCycle implementation **with** the @NoAutoStart annotation.
    @NoAutoStart
    public static class Marked implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testNotMarkedWithNoAutoStart() {
        // null should be considered "marked" (i.e., not unmarked)
        assertFalse("null should be treated as marked", NoAutoStartUtil.notMarkedWithNoAutoStart(null));

        // An object that does not carry the @NoAutoStart annotation must return true
        Unmarked unmarked = new Unmarked();
        assertTrue("Unmarked LifeCycle should return true", NoAutoStartUtil.notMarkedWithNoAutoStart(unmarked));

        // An object that carries the @NoAutoStart annotation must return false
        Marked marked = new Marked();
        assertFalse("Marked LifeCycle should return false", NoAutoStartUtil.notMarkedWithNoAutoStart(marked));
    }
}
