package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }
        };

        // Before start() the layout must report not started
        assertFalse("Layout should not be started before start()", layout.isStarted());

        // After start() the layout must report started
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // After stop() the layout must report not started again
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());
    }
}
