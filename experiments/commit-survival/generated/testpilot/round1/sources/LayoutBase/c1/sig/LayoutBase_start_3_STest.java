package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_start_3_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Simple stub implementation – not relevant for the start test
                return null;
            }
        };

        // Before start the layout must report not started
        assertFalse("Layout should not be started before start() is called", layout.isStarted());

        // Invoke start and verify the state changes to started
        layout.start();
        assertTrue("Layout should be started after start() is called", layout.isStarted());

        // Calling start again must leave the layout in the started state without side‑effects
        layout.start();
        assertTrue("Layout should remain started after a second start() call", layout.isStarted());
    }
}
