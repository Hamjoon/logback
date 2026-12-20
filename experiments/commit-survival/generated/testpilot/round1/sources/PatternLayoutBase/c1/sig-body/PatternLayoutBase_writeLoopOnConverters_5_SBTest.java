package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code writeLoopOnConverters(E)} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_writeLoopOnConverters_5_SBTest {

    /**
     * Simple concrete subclass exposing the protected method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        /** Expose the protected method. */
        String invokeWriteLoopOnConverters(String event) {
            return super.writeLoopOnConverters(event);
        }
    }

    /**
     * Minimal converter that appends a fixed string to the output.
     */
    private static class DummyConverter extends PatternLayoutBase.Converter<String> {
        private final String toAppend;

        DummyConverter(String toAppend) {
            this.toAppend = toAppend;
        }

        @Override
        public void write(StringBuilder sbuf, String event) {
            sbuf.append(toAppend);
        }
    }

    @Test
    public void testWriteLoopOnConverters() {
        // -------------------------------------------------
        // Scenario 1: a chain of two converters should concatenate their output.
        // -------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();

        // Build converter chain: "foo" -> "bar"
        DummyConverter first = new DummyConverter("foo");
        DummyConverter second = new DummyConverter("bar");
        first.setNext(second);
        layout.head = first; // directly set the protected field

        String result = layout.invokeWriteLoopOnConverters("ignored-event");
        assertThat("Combined output of two converters", result, Matchers.is("foobar"));

        // -------------------------------------------------
        // Scenario 2: when head is null the method should return an empty string.
        // -------------------------------------------------
        TestPatternLayout emptyLayout = new TestPatternLayout();
        emptyLayout.head = null; // explicitly ensure no converters

        String emptyResult = emptyLayout.invokeWriteLoopOnConverters("any-event");
        assertThat("Result should be empty when no converters are present", emptyResult, Matchers.is(""));
    }
}
