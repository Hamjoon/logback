package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_writeLoopOnConverters_5_SBTest {

    @Test
    public void testWriteLoopOnConverters() {
        // -----------------------------------------------------------------
        // 1) When the head converter is null the method should return an empty
        //    string (the StringBuilder is created but nothing is appended).
        // -----------------------------------------------------------------
        TestLayout layout = new TestLayout();
        layout.setHead(null);
        String emptyResult = layout.invokeWriteLoop("anyEvent");
        assertEquals("Result should be empty when head is null", "", emptyResult);

        // -----------------------------------------------------------------
        // 2) When a chain of converters is present each converter should write
        //    its contribution to the StringBuilder in order.
        // -----------------------------------------------------------------
        DummyConverter first = new DummyConverter("Hello");
        DummyConverter second = new DummyConverter("World");
        first.setNext(second);               // link the chain
        layout.setHead(first);               // set the head of the chain

        String chainedResult = layout.invokeWriteLoop("anyEvent");
        assertEquals("Result should be concatenation of both converters",
                     "HelloWorld", chainedResult);
    }

    // -----------------------------------------------------------------
    // Helper subclass exposing the protected writeLoopOnConverters method
    // -----------------------------------------------------------------
    private static class TestLayout extends PatternLayoutBase<String> {
        // expose the protected method for testing
        String invokeWriteLoop(String event) {
            return writeLoopOnConverters(event);
        }

        // allow the test to set the head of the converter chain
        void setHead(Converter<String> head) {
            this.head = head;
        }

        // No need to implement start/stop for this test
        @Override
        public void start() { }
        @Override
        public void stop() { }
    }

    // -----------------------------------------------------------------
    // Minimal Converter implementation that appends a fixed string.
    // -----------------------------------------------------------------
    private static class DummyConverter extends Converter<String> {
        private final String payload;

        DummyConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public void write(StringBuilder sbuf, String event) {
            sbuf.append(payload);
        }
    }
}
