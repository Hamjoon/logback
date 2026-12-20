package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link DynamicConverter#setContext(Context)}.
 */
public class DynamicConverter_setContext_7_STest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it. The {@code convert} method is irrelevant for this test.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    /**
     * A concrete {@link Converter} implementation that records the {@link Context}
     * passed to {@code setContext}. This allows us to verify that the inner
     * converter receives the same context as the outer {@link DynamicConverter}.
     */
    private static class RecordingConverter extends Converter<String> {
        Context receivedContext;

        @Override
        public String convert(String event) {
            return null;
        }

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            super.setContext(context);
        }
    }

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create the objects we need
        Context mockContext = org.mockito.Mockito.mock(Context.class);

        TestDynamicConverter outer = new TestDynamicConverter();
        RecordingConverter inner = new RecordingConverter();

        // Inject the concrete inner converter into the protected 'converter' field
        Field converterField = DynamicConverter.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(outer, inner);

        // Act: call the method under test
        outer.setContext(mockContext);

        // Assert: the outer converter should now hold the supplied context
        assertSame("Context should be stored in the outer DynamicConverter",
                mockContext, outer.getContext());

        // Verify that the inner converter received the same context
        assertSame("Inner converter should receive the same context",
                mockContext, inner.receivedContext);
    }
}
