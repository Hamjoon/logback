package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        AppenderRefModelHandler handler = new AppenderRefModelHandler();

        // Act: invoke the protected method via the public API (it is protected, but we are in the same package)
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly AppenderRefModel.class
        assertEquals("The supported model class should be AppenderRefModel.class",
                AppenderRefModel.class, result);
    }
}
