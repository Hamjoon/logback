package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_start_3_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete LayoutBase instance via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Verify the layout is not started before invoking start()
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Invoke the method under test
        layout.start();

        // Verify that start() has set the internal started flag to true
        assertTrue("Layout should be started after calling start()", layout.isStarted());
    }
}
