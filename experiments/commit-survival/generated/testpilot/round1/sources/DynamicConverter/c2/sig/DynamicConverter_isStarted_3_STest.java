package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // Initially the converter should not be started
        assertFalse("Converter should be not started before start()", converter.isStarted());

        // After calling start(), it should report as started
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // After calling stop(), it should report as not started again
        converter.stop();
        assertFalse("Converter should be not started after stop()", converter.isStarted());
    }
}
