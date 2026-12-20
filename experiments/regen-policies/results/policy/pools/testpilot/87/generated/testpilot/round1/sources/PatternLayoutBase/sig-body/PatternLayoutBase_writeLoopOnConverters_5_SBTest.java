package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_writeLoopOnConverters_5_SBTest {

    /**
     * Concrete subclass exposing the protected {@code writeLoopOnConverters} method
     * and allowing the head converter to be set.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        String invokeWriteLoop(String event) {
            return super.writeLoopOnConverters(event);
        }

        void setHead(Converter<String> head) {
            this.head = head;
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
