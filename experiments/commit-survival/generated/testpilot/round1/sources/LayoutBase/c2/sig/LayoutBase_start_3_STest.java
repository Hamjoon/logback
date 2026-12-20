package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_start_3_STest {

    /**
     * Simple concrete implementation of {@link LayoutBase} required for testing.
     */
    private static class DummyLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No real formatting needed for the test.
            return null;
        }
    }

    @Test
    public void testStart() {
        DummyLayout layout = new DummyLayout();

        // Before start the layout must report not started.
        assertFalse("Layout should not be started initially", layout.isStarted());

        // First start – should transition to started state.
        layout.start();
        assertTrue("Layout should be started after first start()", layout.isStarted());

        // Subsequent start calls must be idempotent – the state stays started.
        layout.start();
        assertTrue("Layout should remain started after a second start()", layout.isStarted());
    }
}
