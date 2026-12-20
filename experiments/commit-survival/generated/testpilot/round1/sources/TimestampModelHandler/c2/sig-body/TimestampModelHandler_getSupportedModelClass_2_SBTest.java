package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the handler instance
        TimestampModelHandler handler = new TimestampModelHandler();

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<TimestampModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be TimestampModel.class
        assertEquals("The supported model class should be TimestampModel.class",
                     TimestampModel.class, supportedClass);
    }
}
