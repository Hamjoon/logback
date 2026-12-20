package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method
     * visible for testing.
     */
    private static class TestableTimestampModelHandler extends TimestampModelHandler {
        public Class<TimestampModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableTimestampModelHandler handler = new TestableTimestampModelHandler();

        Class<TimestampModel> supportedClass = handler.exposeGetSupportedModelClass();

        // The handler must report {@link TimestampModel} as the supported model class.
        assertEquals("Supported model class should be TimestampModel.class",
                TimestampModel.class, supportedClass);

        // Additionally verify that the returned class is a subclass of Model.
        assertTrue("Supported class should be assignable to Model",
                Model.class.isAssignableFrom(supportedClass));
    }
}
