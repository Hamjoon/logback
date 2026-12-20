package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }
        };

        // Initially the layout should not be started
        assertFalse("Layout should be not started before start()", layout.isStarted());

        // After start() it must report started
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // After stop() it must report not started again
        layout.stop();
        assertFalse("Layout should be not started after stop()", layout.isStarted());

        // Re‑starting should set the flag back to true
        layout.start();
        assertTrue("Layout should be started after a second start()", layout.isStarted());
    }
}
