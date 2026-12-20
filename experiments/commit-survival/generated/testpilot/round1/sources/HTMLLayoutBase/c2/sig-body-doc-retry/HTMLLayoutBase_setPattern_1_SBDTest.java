package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SBDTest {

    @Test
    public void testSetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String doLayout(Object event) {
                // No real formatting needed for this test
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not need any converters
                return Collections.emptyMap();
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
