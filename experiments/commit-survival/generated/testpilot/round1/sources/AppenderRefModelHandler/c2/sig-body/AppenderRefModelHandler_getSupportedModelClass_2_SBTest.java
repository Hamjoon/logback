package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        AppenderRefModelHandler handler = new AppenderRefModelHandler();

        // Act: invoke the method we want to verify
        Class<? extends AppenderRefModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly AppenderRefModel.class
        assertEquals("Supported model class should be AppenderRefModel.class",
                     AppenderRefModel.class, supportedClass);
    }
}
