package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_SDTest {

    /**
     * A concrete {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test we can return an empty map.
            return new HashMap<>();
        }

        void invokeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }
    }

    /**
     * Simple {@link Converter} implementation that records the {@link Context}
     * passed to {@code setContext}. It also provides a package‑private setter
     * for the {@code next} link so we can build a chain without using reflection.
     */
    private static class DummyConverter extends Converter<Object> {
        private Context receivedContext;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
        }

        Context getReceivedContext() {
            return receivedContext;
        }

        // The field {@code next} is protected in the superclass, therefore we can
        // assign it directly from a subclass.
        void setNextConverter(Converter<Object> next) {
            this.next = next;
        }

        @Override
        public String convert(Object event) {
            // No actual conversion needed for the test – just return an empty string.
            return "";
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange – create a mock Context and a layout instance
        Context mockContext = Mockito.mock(Context.class);
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext); // LayoutBase#setContext stores the context

        // Build a chain of two DummyConverters: head -> tail
        DummyConverter head = new DummyConverter();
        DummyConverter tail = new DummyConverter();
        head.setNextConverter(tail); // link the converters

        // Act – invoke the protected method via the test subclass
        layout.invokeSetContextForConverters(head);

        // Assert – both converters must have received the same Context instance
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getReceivedContext());
        assertSame("Tail converter should receive the layout's context",
                mockContext, tail.getReceivedContext());
    }
}
