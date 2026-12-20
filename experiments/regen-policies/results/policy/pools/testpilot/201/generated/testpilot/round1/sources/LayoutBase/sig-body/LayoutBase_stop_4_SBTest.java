package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_stop_4_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple stub implementation
                return null;
            }
        };

        // Initially the layout should not be started
        assertFalse("Layout should be not started before start()", layout.isStarted());

        // Start the layout and verify the state
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Invoke stop() and verify that the started flag is cleared
        layout.stop();
        assertFalse("Layout should be not started after stop()", layout.isStarted());
    }
}
