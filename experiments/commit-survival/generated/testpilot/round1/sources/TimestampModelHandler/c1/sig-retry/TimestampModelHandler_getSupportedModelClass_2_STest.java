package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.spi.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context instance required by the handler's constructor
        ContextBase context = new ContextBase();

        // Act: instantiate the handler with the context and invoke the protected method
        TimestampModelHandler handler = new TimestampModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be TimestampModel.class
        assertEquals("The supported model class should be TimestampModel.class",
                     TimestampModel.class, supportedClass);
    }
}
