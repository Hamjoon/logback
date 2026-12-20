package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it and invoke {@code start()}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not relevant for this test
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a concrete converter and a mock Context
        TestDynamicConverter converter = new TestDynamicConverter();
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        // Act: invoke start()
        converter.start();

        // Assert: the converter reports being started and retains the supplied context
        assertTrue("Converter should be started after start() is called", converter.isStarted());
        assertSame("Converter should keep the context that was set", mockContext, converter.getContext());
    }
}
