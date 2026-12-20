package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code getSupportedModelClass()}
     * method for testing purposes.
     */
    private static class TestableInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        public Class<? extends InsertFromJNDIModel> exposeSupportedModelClass() {
            return getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler();
        Class<? extends InsertFromJNDIModel> supportedClass = handler.exposeSupportedModelClass();

        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be InsertFromJNDIModel",
                InsertFromJNDIModel.class, supportedClass);
    }
}
