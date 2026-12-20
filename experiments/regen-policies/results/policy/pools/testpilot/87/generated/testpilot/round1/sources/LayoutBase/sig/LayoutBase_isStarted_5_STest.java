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
        // Create a minimal concrete LayoutBase implementation.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple pass‑through; the actual content is irrelevant for this test.
                return event;
            }
        };

        // Initially the layout must not be started.
        assertThat("Layout should be not started initially", layout.isStarted(), Matchers.is(false));

        // After start() it must report started.
        layout.start();
        assertThat("Layout should be started after start()", layout.isStarted(), Matchers.is(true));

        // After stop() it must report not started again.
        layout.stop();
        assertThat("Layout should be not started after stop()", layout.isStarted(), Matchers.is(false));
    }
}
