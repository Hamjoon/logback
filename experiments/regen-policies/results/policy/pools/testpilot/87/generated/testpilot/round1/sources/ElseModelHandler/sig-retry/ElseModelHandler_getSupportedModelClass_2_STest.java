package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModelHandler_getSupportedModelClass_2_STest {

    // Subclass that supplies the required Context to the superclass constructor
    private static class TestableElseModelHandler extends ElseModelHandler {
        public TestableElseModelHandler(Context context) {
            super(context);
        }

        @SuppressWarnings("unchecked")
        public Class<ElseModel> exposeGetSupportedModelClass() {
            // getSupportedModelClass() returns Class<?>, so we cast safely for the test
            return (Class<ElseModel>) super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Use Logback's simple Context implementation
        Context context = new ContextBase();

        TestableElseModelHandler handler = new TestableElseModelHandler(context);
        Class<ElseModel> supportedClass = handler.exposeGetSupportedModelClass();

        assertNotNull("Supported model class should not be null", supportedClass);
        assertEquals("Supported model class should be ElseModel.class",
                ElseModel.class, supportedClass);
    }
}
