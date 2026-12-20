package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // simple stub implementation
                return "";
            }
        };

        // Provide a Context (required by ContextAwareBase)
        Context context = new ContextBase();
        converter.setContext(context);

        // Start the converter and verify it is started
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter and verify the started flag is cleared
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());

        // Stopping again must leave the state unchanged (still not started)
        converter.stop();
        assertFalse("Converter should remain not started after a second stop()", converter.isStarted());
    }
}
