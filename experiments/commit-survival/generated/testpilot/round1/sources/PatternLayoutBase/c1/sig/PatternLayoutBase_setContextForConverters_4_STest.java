package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_STest {

    /**
     * A concrete subclass of {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        void invokeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }

        @Override
        public String doLayout(Object event) {
            return null; // not needed for this test
        }
    }

    /**
     * Simple {@link Converter} implementation that records the {@link Context}
     * it receives via {@code setContext}.
     */
    private static class DummyConverter extends Converter<Object> {
        private Context receivedContext;

        @Override
        public void setContext(Context context) {
            super.setContext(context);
            this.receivedContext = context;
        }

        Context getReceivedContext() {
            return receivedContext;
        }
    }

    @Test
    public void testSetContextForConverters() throws Exception {
        // Arrange – create a mock Context and two linked converters
        Context mockContext = Mockito.mock(Context.class);
        DummyConverter head = new DummyConverter();
        DummyConverter tail = new DummyConverter();

        // Link the converters (the 'next' field is package‑private in Logback)
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(head, tail);   // head.next = tail

        // Act – invoke the protected method via the test subclass
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);               // give the layout a context
        layout.invokeSetContextForConverters(head);   // the method under test

        // Assert – both converters should have received the same context
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getReceivedContext());
        assertSame("Tail converter should receive the layout's context",
                mockContext, tail.getReceivedContext());
    }
}
