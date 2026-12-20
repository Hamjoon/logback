package ch.qos.logback.core.sift;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_STest {

    // Subclass that makes the protected method accessible for testing
    private static class TestHandler extends NOPSiftModelHandler {
        public TestHandler() {
            // NOPSiftModelHandler requires a Context; provide a simple ContextBase instance.
            super(new ContextBase());
        }

        public Class<SiftModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<SiftModel> result = handler.exposeGetSupportedModelClass();
        assertNotNull("Supported model class should not be null", result);
        assertEquals("Supported model class should be SiftModel.class", SiftModel.class, result);
    }
}
