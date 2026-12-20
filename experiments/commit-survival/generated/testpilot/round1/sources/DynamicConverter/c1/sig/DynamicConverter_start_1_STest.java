package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_STest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it and invoke {@code start()}.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        protected String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a concrete converter and give it a mock Context.
        TestConverter converter = new TestConverter();
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        // Pre‑condition: the converter must not be started yet.
        assertFalse("Converter should be stopped before start()", converter.isStarted());

        // Act: start the converter.
        converter.start();

        // Assert: after start() the LifeCycle flag must be true.
        assertTrue("Converter should be started after calling start()", converter.isStarted());

        // The ContextAwareBase implementation of start() does not modify the
        // context, but we can still verify that the same context instance is retained.
        assertSame("Context should remain unchanged after start()", mockContext, converter.getContext());
    }
}
