package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#isStarted()}.
 */
public class DynamicConverter_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                return event; // trivial implementation
            }
        };

        // Mock a Context and attach it (not strictly required for isStarted,
        // but mimics realistic usage)
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        // Initially the converter should not be started
        assertFalse("Converter should be stopped before start()", converter.isStarted());

        // After start() it must report started
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // After stop() it must report stopped again
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }
}
