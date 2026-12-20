package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_stop_4_STest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Minimal implementation – not used in this test
                return event;
            }
        };

        // Initially the layout must not be started
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Start the layout and verify the state
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Stop the layout and verify that it is no longer started
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());

        // Stopping again must leave the layout in the stopped state without error
        layout.stop();
        assertFalse("Layout should remain stopped after a second stop()", layout.isStarted());
    }
}
