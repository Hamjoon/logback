package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModelHandler_getSupportedModelClass_2_STest {

    // Subclass to expose the protected method for testing
    private static class TestableElseModelHandler extends ElseModelHandler {
        public Class<ElseModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableElseModelHandler handler = new TestableElseModelHandler();
        Class<ElseModel> supportedClass = handler.exposeGetSupportedModelClass();
        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be ElseModel.class",
                ElseModel.class, supportedClass);
    }
}
