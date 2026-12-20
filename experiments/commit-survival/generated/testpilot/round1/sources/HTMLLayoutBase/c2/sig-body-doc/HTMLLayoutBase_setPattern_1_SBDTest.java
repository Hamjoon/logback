package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SBDTest {

    @Test
    public void testSetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<ILoggingEvent> layout = new HTMLLayoutBase<ILoggingEvent>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String doLayout(ILoggingEvent event) {
                // No real formatting needed for this test
                return "";
            }
        };

        // Define a pattern and set it
        String pattern = "%msg %n %level";
        layout.setPattern(pattern);

        // Verify that the pattern was stored correctly
        assertEquals("Pattern should be stored unchanged", pattern, layout.getPattern());

        // Provide a mock Context so that start() does not fail with NPE
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Starting the layout forces the pattern to be parsed; it should start without error
        layout.start();
        assertTrue("Layout should be started after setting a valid pattern", layout.isStarted());

        // The pattern should remain unchanged after start()
        assertEquals("Pattern should remain unchanged after start()", pattern, layout.getPattern());
    }
}
