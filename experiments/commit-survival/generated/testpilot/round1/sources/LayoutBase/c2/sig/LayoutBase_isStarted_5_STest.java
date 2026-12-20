package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LayoutBase#isStarted()}.
 */
public class LayoutBase_isStarted_5_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete LayoutBase instance.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple pass‑through implementation; the actual content is irrelevant for this test.
                return event;
            }
        };

        // Initially the layout must not be started.
        assertFalse("Layout should not be started before start() is called", layout.isStarted());

        // After start() it must report started.
        layout.start();
        assertTrue("Layout should be started after start() is called", layout.isStarted());

        // After stop() it must report not started again.
        layout.stop();
        assertFalse("Layout should not be started after stop() is called", layout.isStarted());

        // Verify that repeated start/stop cycles behave consistently.
        layout.start();
        assertTrue(layout.isStarted());
        layout.stop();
        assertFalse(layout.isStarted());
    }
}
