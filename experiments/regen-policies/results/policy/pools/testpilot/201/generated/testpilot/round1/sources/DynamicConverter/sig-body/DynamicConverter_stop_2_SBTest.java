package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link DynamicConverter#stop()} implementation.
 */
public class DynamicConverter_stop_2_SBTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it and exercise the {@code stop()} method.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock Context and a concrete DynamicConverter instance.
        Context mockContext = Mockito.mock(Context.class);
        TestConverter converter = new TestConverter();

        // The converter must be aware of a context before it can be started.
        converter.setContext(mockContext);
        // Start the converter so that the internal 'started' flag becomes true.
        converter.start();

        // Verify the pre‑condition: the converter reports it is started.
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Act: invoke the method under test.
        converter.stop();

        // Assert: the 'started' flag must now be false.
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
