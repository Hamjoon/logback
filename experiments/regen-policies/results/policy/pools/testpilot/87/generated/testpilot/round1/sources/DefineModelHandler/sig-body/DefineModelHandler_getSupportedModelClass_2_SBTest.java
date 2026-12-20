package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Subclass that exposes the protected {@code getSupportedModelClass()} method
     * as a public method so it can be invoked from the test.
     */
    private static class TestDefineModelHandler extends DefineModelHandler {
        public Class<DefineModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestDefineModelHandler handler = new TestDefineModelHandler();
        Class<DefineModel> result = handler.exposeGetSupportedModelClass();
        assertEquals("DefineModelHandler should support DefineModel class", DefineModel.class, result);
    }
}
