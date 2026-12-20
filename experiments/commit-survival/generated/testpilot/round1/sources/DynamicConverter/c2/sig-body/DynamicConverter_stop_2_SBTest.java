package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_stop_2_SBTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * exercise the {@code start()} and {@code stop()} lifecycle methods.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return "";
        }
    }

    @Test
    public void testStop() {
        // Arrange: create and start the converter.
        TestConverter converter = new TestConverter();
        converter.start();

        // Verify that the converter reports being started.
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Act: stop the converter.
        converter.stop();

        // Assert: the started flag must be cleared.
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
