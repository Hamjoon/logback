package ch.qos.logback.core.sift;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context required by the handler's constructor
        ContextBase context = new ContextBase();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<SiftModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                     SiftModel.class, supportedClass);
    }
}
