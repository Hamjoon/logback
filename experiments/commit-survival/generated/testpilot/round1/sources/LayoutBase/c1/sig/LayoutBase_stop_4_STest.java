package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LayoutBase#stop()}.
 */
public class LayoutBase_stop_4_STest {

    @Test
    public void testStop() {
        // Create a concrete LayoutBase instance (LayoutBase is abstract)
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real formatting needed for this test
                return null;
            }
        };

        // Initially the layout must not be started
        assertFalse("Layout should be stopped initially", layout.isStarted());

        // Start the layout and verify the state
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Stop the layout and verify the state changes to stopped
        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());

        // Calling stop() again must leave the layout stopped and must not throw
        layout.stop();
        assertThat("Layout remains stopped after a second stop()", layout.isStarted(),
                Matchers.is(false));
    }
}
