package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_start_3_STest {

    @Test
    public void testStart() {
        // Create a concrete LayoutBase instance via an anonymous subclass.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple implementation not relevant for this test.
                return event;
            }
        };

        // Before start, the layout must not be started.
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Invoke the start method.
        layout.start();

        // After start, the layout must report that it is started.
        assertTrue("Layout should be started after calling start()", layout.isStarted());

        // Calling start again must keep the started flag true (idempotent).
        layout.start();
        assertTrue("Layout should remain started after a second start()", layout.isStarted());
    }
}
