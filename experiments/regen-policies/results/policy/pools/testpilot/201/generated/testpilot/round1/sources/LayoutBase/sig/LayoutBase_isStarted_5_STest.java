package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.LayoutBase
// public boolean isStarted()
public class LayoutBase_isStarted_5_STest {

    // Minimal concrete implementation of LayoutBase for testing purposes
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual layout logic needed for the isStarted test
            return null;
        }
    }

    @Test
    public void testIsStarted() {
        TestLayout layout = new TestLayout();

        // Initially the layout should not be started
        assertFalse("Layout should not be started before start()", layout.isStarted());

        // After calling start(), isStarted() should return true
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // After calling stop(), isStarted() should return false again
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());
    }
}
