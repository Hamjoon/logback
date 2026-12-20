package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_start_3_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract LayoutBase.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test.
                return null;
            }
        };

        // Verify the layout is not started initially.
        assertFalse(layout.isStarted());

        // Call the method under test.
        layout.start();

        // Verify that start() correctly marks the layout as started.
        assertTrue(layout.isStarted());
    }
}
