package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DynamicConverter_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // Minimal implementation – not used in this test
                return "";
            }
        };

        // Start the converter to set the internal 'started' flag to true
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Invoke the method under test
        converter.stop();

        // Verify that the 'started' flag has been cleared
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
