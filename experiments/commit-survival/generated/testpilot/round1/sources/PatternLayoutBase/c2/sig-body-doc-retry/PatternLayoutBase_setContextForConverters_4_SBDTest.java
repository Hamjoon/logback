package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_SBDTest {

    /**
     * A concrete subclass of {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestLayout extends PatternLayoutBase<String> {

        // The abstract {@code doLayout} method is not needed for this test.
        @Override
        public String doLayout(String event) {
            return null;
        }

        /** Required abstract method – we do not need any converters for this test. */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /** Public wrapper that forwards to the protected method under test. */
        public void callSetContextForConverters(Converter<String> head) {
            setContextForConverters(head);
        }
    }

    /**
     * Minimal {@link Converter} implementation that records the {@link Context}
     * it receives via {@code setContext}.
     */
    private static class TestConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }

        /** Expose the (possibly private) {@code context} field for assertions. */
        public Context getContext() {
            // The {@code context} field may be private in newer Logback versions,
            // so we obtain it via reflection.
            try {
                Class<?> clazz = this.getClass();
                while (clazz != null) {
                    try {
                        Field f = clazz.getDeclaredField("context");
                        f.setAccessible(true);
                        return (Context) f.get(this);
                    } catch (NoSuchFieldException ignored) {
                        // Move up the hierarchy.
                        clazz = clazz.getSuperclass();
                    }
                }
                throw new IllegalStateException("Field 'context' not found in class hierarchy");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: mock a Context and configure a layout with it.
        Context mockContext = Mockito.mock(Context.class);
        TestLayout layout = new TestLayout();
        layout.setContext(mockContext);

        // Build a simple converter chain: head -> next.
        TestConverter head = new TestConverter();
        TestConverter next = new TestConverter();
        head.setNext(next);

        // Act: invoke the protected method via the public wrapper.
        layout.callSetContextForConverters(head);

        // Assert: both converters in the chain should have received the layout's context.
        assertSame("Head converter should have the layout's context", mockContext, head.getContext());
        assertSame("Next converter should have the layout's context", mockContext, next.getContext());
    }
}
