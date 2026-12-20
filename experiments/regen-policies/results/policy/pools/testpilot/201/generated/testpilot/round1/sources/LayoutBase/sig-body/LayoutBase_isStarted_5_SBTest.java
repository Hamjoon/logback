package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete LayoutBase instance via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple pass‑through implementation for testing purposes
                return event;
            }
        };

        // Initially the layout should not be started
        assertFalse("Layout should be not started before start()", layout.isStarted());

        // After calling start(), the layout must report started
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // After calling stop(), the layout must report not started again
        layout.stop();
        assertFalse("Layout should be not started after stop()", layout.isStarted());
    }
}
