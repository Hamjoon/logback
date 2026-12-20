package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#isStarted()}.
 */
public class DynamicConverter_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Mock a Context – the converter does not use it for the start/stop logic,
        // but the setter is part of the public API.
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // Attach the mocked context.
        converter.setContext(mockContext);

        // Before start() the converter must report not started.
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // After start() it should be started.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // After stop() it should report not started again.
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
