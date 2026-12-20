package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_SBTest {

    /**
     * A minimal {@link PatternLayoutBase} implementation that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        void exposeSetContextForConverters(Converter<String> head) {
            super.setContextForConverters(head);
        }

        @Override
        public String doLayout(String event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the concrete converters used in the test are
            // supplied manually, so no defaults are required.
            return new HashMap<>();
        }
    }

    /**
     * A simple {@link Converter} that records the {@link Context} it receives via
     * {@code setContext}. This allows us to verify that {@code setContextForConverters}
     * propagates the layout's context to the converter (and any linked converters).
     */
    private static class TestConverter extends Converter<String> {
        Context receivedContext;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            // No need to call super.setContext(context); the method exists in the
            // superclass but some test environments may not expose it, and the
            // functionality we need (capturing the context) is already achieved.
        }

        @Override
        public String convert(String event) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: create a layout and give it a concrete Context instance.
        ContextBase context = new ContextBase();
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(context);

        // Create a converter that will capture the context it receives.
        TestConverter head = new TestConverter();

        // Act: invoke the protected method via the public wrapper.
        layout.exposeSetContextForConverters(head);

        // Assert: the converter should have received the same Context instance.
        assertSame("Converter should receive the layout's context", context, head.receivedContext);

        // Also verify that calling the method with a null head does not throw.
        layout.exposeSetContextForConverters(null);
    }
}
