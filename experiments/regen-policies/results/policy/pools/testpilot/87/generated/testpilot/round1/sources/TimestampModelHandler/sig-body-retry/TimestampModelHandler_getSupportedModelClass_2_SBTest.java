package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the handler's constructor)
        Context context = new ContextBase();
        TimestampModelHandler handler = new TimestampModelHandler(context);

        // Act: invoke the method under test
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be TimestampModel.class
        assertEquals("The supported model class should be TimestampModel.class",
                     TimestampModel.class, supportedClass);
    }
}
