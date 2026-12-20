package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_stop_4_SBTest {

    @Test
    public void testStop() {
        // Create a concrete LayoutBase instance via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(Object event) {
                // Minimal implementation for testing purposes
                return null;
            }
        };

        // Start the layout to set the internal 'started' flag to true
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Invoke stop() and verify that the 'started' flag is cleared
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());
    }
}
