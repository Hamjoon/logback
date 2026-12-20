package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_stop_4_STest {

    @Test
    public void testStop() {
        // Create a concrete LayoutBase instance via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Initially the layout should not be started
        assertFalse("Layout should be initially stopped", layout.isStarted());

        // Start the layout and verify the state
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Stop the layout and verify that it is no longer started
        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());

        // Stopping an already stopped layout should leave the state unchanged and not throw
        layout.stop();
        assertFalse("Layout should remain stopped after a second stop()", layout.isStarted());
    }
}
