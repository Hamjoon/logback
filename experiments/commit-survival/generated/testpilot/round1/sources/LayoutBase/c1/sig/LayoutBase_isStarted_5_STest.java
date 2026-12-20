package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link LayoutBase#isStarted()}.
 */
public class LayoutBase_isStarted_5_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete LayoutBase instance via an anonymous subclass.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple pass‑through implementation for testing purposes.
                return event;
            }
        };

        // Initially the layout should not be started.
        assertFalse("Layout should be not started initially", layout.isStarted());

        // After calling start(), isStarted() must return true.
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // After calling stop(), isStarted() must return false again.
        layout.stop();
        assertFalse("Layout should be not started after stop()", layout.isStarted());
    }
}
