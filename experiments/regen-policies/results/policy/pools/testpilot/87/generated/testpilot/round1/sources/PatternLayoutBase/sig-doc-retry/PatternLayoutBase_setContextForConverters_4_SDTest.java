package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Fixed test for {@link PatternLayoutBase#setContextForConverters(Converter)}.
 */
public class PatternLayoutBase_setContextForConverters_4_SDTest {

    /**
     * Concrete subclass that supplies the required abstract method.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters are needed for this test.
            return Collections.emptyMap();
        }

        void invokeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }
    }

    /**
     * Simple concrete converter that records the context it receives.
     */
    private static class TestConverter extends Converter<Object> {
        private Context receivedContext;
        private Converter<Object> next;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            super.setContext(context);
        }

        @Override
        public Converter<Object> getNext() {
            return next;
        }

        void setNext(Converter<Object> next) {
            this.next = next;
        }

        Context getReceivedContext() {
            return receivedContext;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange
        TestPatternLayout layout = new TestPatternLayout();
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        layout.setContext(mockContext);

        TestConverter head = new TestConverter();
        TestConverter next = new TestConverter();
        head.setNext(next);          // head -> next -> null

        // Act
        layout.invokeSetContextForConverters(head);

        // Assert
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getReceivedContext());
        assertSame("Next converter should receive the layout's context",
                mockContext, next.getReceivedContext());
    }
}
