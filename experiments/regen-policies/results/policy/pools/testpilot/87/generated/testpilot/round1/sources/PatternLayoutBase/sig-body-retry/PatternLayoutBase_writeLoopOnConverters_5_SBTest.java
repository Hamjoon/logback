package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_writeLoopOnConverters_5_SBTest {

    /**
     * Concrete subclass exposing the protected {@code writeLoopOnConverters} method
     * and allowing the head converter to be set.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        /** expose the protected method for testing */
        String invokeWriteLoop(String event) {
            return super.writeLoopOnConverters(event);
        }

        /** allow the test to set the head of the converter chain */
        void setHead(Converter<String> head) {
            this.head = head;
        }

        /** minimal implementation required by {@link PatternLayoutBase} */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No default converters are needed for this test.
            return Collections.emptyMap();
        }
    }

    /**
     * Simple converter that appends a fixed prefix followed by the event string.
     */
    private static class SimpleConverter extends Converter<String> {
        private final String prefix;

        SimpleConverter(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public void write(StringBuilder sbuf, String event) {
            sbuf.append(prefix).append(event);
        }

        /** required abstract method – not used by the test, but must be present */
        @Override
        public String convert(String event) {
            // Return the same string that {@link #write} would produce.
            return prefix + event;
        }
    }

    @Test
    public void testWriteLoopOnConverters() {
        // ----- Scenario 1: non‑empty converter chain -----
        TestPatternLayout layout = new TestPatternLayout();

        // Build a chain: first converter adds "first:", second adds the event itself.
        SimpleConverter first = new SimpleConverter("first:");
        SimpleConverter second = new SimpleConverter("");
        first.setNext(second);
        layout.setHead(first);

        String result = layout.invokeWriteLoop("event");
        assertEquals("first:event", result);

        // ----- Scenario 2: empty (null) head -----
        TestPatternLayout emptyLayout = new TestPatternLayout();
        emptyLayout.setHead(null);
        String emptyResult = emptyLayout.invokeWriteLoop("anything");
        assertEquals("", emptyResult);
    }
}
