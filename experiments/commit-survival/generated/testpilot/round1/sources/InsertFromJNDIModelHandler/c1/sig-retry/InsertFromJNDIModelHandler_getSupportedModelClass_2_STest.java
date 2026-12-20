package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method
     * visible for testing. The superclass {@link InsertFromJNDIModelHandler}
     * requires a {@link ch.qos.logback.core.Context} instance, so we provide a
     * simple {@link ContextBase} implementation.
     */
    private static class TestableInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        public TestableInsertFromJNDIModelHandler() {
            super(new ContextBase()); // satisfy the required constructor argument
        }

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
