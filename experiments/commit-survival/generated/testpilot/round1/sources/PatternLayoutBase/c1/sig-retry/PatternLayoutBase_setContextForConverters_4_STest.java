package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_STest {

    /**
     * Concrete subclass of {@link PatternLayoutBase} that supplies the required
     * abstract method and exposes the protected {@code setContextForConverters}
     * method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test an empty map is sufficient.
            return new HashMap<>();
        }

        void invokeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }
    }

    /**
     * Simple {@link Converter} implementation that records the {@link Context}
     * it receives via {@code setContext} and provides a trivial {@code convert}
     * implementation.
     */
    private static class DummyConverter extends Converter<Object> {
        private Context receivedContext;

        // No @Override annotation – the method exists in the superclass but
        // its visibility may differ across Logback versions.
        public void setContext(Context context) {
            super.setContext(context);
            this.receivedContext = context;
        }

        Context getReceivedContext() {
            return receivedContext;
        }

        @Override
        public String convert(Object event) {
            // Conversion is irrelevant for this test.
            return null;
        }
    }

    @Test
    public void testSetContextForConverters() throws Exception {
        // Arrange – create a mock Context and two linked converters.
        Context mockContext = Mockito.mock(Context.class);
        DummyConverter head = new DummyConverter();
        DummyConverter tail = new DummyConverter();

        // Link the converters (the 'next' field is package‑private in Logback).
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(head, tail);   // head.next = tail

        // Act – invoke the protected method via the test subclass.
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);               // give the layout a context
        layout.invokeSetContextForConverters(head);   // method under test

        // Assert – both converters should have received the same context.
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getReceivedContext());
        assertSame("Tail converter should receive the layout's context",
                mockContext, tail.getReceivedContext());
    }
}
