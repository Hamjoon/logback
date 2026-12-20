package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_start_3_STest {

    @Test
    public void testStart() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual formatting needed for this test
                return null;
            }
        };

        // Before start() the layout must not be marked as started
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Invoke the method under test
        layout.start();

        // After start() the layout must report that it is started
        assertTrue("Layout should be started after calling start()", layout.isStarted());
    }
}
