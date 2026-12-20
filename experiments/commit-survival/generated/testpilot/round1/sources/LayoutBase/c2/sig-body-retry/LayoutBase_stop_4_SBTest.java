package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_stop_4_SBTest {

    // Simple concrete subclass to expose the lifecycle methods
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Minimal implementation required by LayoutBase
            return "";
        }
    }

    @Test
    public void testStop() {
        TestLayout layout = new TestLayout();

        // Initially the layout should not be started
        assertFalse("Layout should be stopped before start()", layout.isStarted());

        // Start the layout and verify it is started
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Stop the layout and verify it is no longer started
        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());
    }
}
