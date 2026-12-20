package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context required by the handler's constructor
        Context context = new ContextBase();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act: invoke the method we want to verify
        Class<? extends AppenderRefModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly AppenderRefModel.class
        assertEquals("Supported model class should be AppenderRefModel.class",
                     AppenderRefModel.class, supportedClass);
    }
}
