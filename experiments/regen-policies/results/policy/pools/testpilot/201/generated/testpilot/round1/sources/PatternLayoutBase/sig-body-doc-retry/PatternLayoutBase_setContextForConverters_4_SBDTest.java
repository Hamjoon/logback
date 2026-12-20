package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_SBDTest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutBase} that exposes the
     * protected {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters needed for this test.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // No custom converters needed for this test.
            return Collections.emptyMap();
        }

        @Override
        public String doLayout(String event) {
            // Not used in this test.
            return null;
        }

        /** Exposes the protected method so the test can invoke it. */
        public void publicSetContextForConverters(Converter<String> head) {
            setContextForConverters(head);
        }
    }

    /**
     * A simple {@link Converter} implementation that records the {@link Context}
     * it receives via {@code setContext}.
     */
    private static class DummyConverter extends Converter<String> {
        Context receivedContext;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            // No need to call super.setContext(context); the context is stored here.
        }

        @Override
        public String convert(String event) {
            // Not needed for this test.
            return null;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: create a layout and a dummy context.
        ContextBase context = new ContextBase();
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(context);

        // Create a dummy converter (head of the chain).
        DummyConverter head = new DummyConverter();

        // Act: invoke the method under test.
        layout.publicSetContextForConverters(head);

        // Assert: the converter should have received the same context as the layout.
        assertNotNull("Converter should have a context after setContextForConverters", head.receivedContext);
        assertSame("Converter's context must be the layout's context", context, head.receivedContext);
    }
}
