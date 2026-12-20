package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModelHandler_getSupportedModelClass_2_STest {

    // Subclass to expose the protected method as public for testing
    private static class TestableElseModelHandler extends ElseModelHandler {
        public TestableElseModelHandler() {
            // ElseModelHandler requires a Context; ContextBase is a concrete implementation.
            super(new ContextBase());
        }

        public Class<ElseModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableElseModelHandler handler = new TestableElseModelHandler();
        Class<ElseModel> supportedClass = handler.exposeGetSupportedModelClass();
        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be ElseModel", ElseModel.class, supportedClass);
    }
}
