package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code writeLoopOnConverters(E)} method of {@link PatternLayoutBase}.
 * The method is exercised via a concrete subclass that simply delegates to it from {@code doLayout}.
 */
public class PatternLayoutBase_writeLoopOnConverters_5_STest {

    @Test
    public void testWriteLoopOnConverters() {
        // ----- arrange -------------------------------------------------------
        // Create a concrete layout that uses String as the event type.
        TestPatternLayout layout = new TestPatternLayout();
        // Provide a minimal context required by the layout.
        layout.setContext(new ContextBase());
        // Use the simplest pattern that just outputs the message (%msg).
        layout.setPattern("%msg");
        // Initialise the layout – this parses the pattern and builds the converter chain.
        layout.start();

        // ----- act -----------------------------------------------------------
        // The layout's doLayout method simply forwards to the protected method under test.
        String result = layout.doLayout("hello‑world");

        // ----- assert ---------------------------------------------------------
        // The output should be exactly the message supplied as the event.
        assertEquals("hello‑world", result);
    }

    /**
     * Concrete subclass exposing the protected {@code writeLoopOnConverters} method.
     * The generic type is {@code String} so that the event can be a plain string.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        /**
         * Provide a minimal default converter map containing only the {@code %msg}
         * converter needed for this test.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("msg", MessageConverter.class.getName());
            return map;
        }

        @Override
        public String doLayout(String event) {
            // Directly invoke the method we want to test.
            return writeLoopOnConverters(event);
        }

        /**
         * Simple converter that returns the event itself – mimics the behaviour of
         * the standard {@code %msg} converter.
         */
        public static class MessageConverter extends Converter<String> {
            @Override
            public String convert(String event) {
                return event;
            }
        }
    }
}
