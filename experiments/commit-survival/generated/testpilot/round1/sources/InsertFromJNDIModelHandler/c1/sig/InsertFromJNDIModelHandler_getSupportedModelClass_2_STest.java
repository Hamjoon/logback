package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method
     * visible for testing.
     */
    private static class TestableInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        public Class<?> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler();
        Class<?> supportedClass = handler.exposeGetSupportedModelClass();

        // The handler should report that it supports InsertFromJNDIModel
        assertEquals("Supported model class should be InsertFromJNDIModel",
                InsertFromJNDIModel.class, supportedClass);
    }
}
