package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_STest {

    /**
     * Helper subclass that makes the protected {@code getSupportedModelClass()}
     * method visible for testing.
     */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {
        public Class<PropertyModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler();
        Class<PropertyModel> supportedClass = handler.exposeSupportedModelClass();

        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be PropertyModel.class",
                PropertyModel.class, supportedClass);
    }
}
