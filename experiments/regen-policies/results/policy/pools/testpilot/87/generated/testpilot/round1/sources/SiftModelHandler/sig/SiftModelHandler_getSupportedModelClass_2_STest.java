package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModelHandler_getSupportedModelClass_2_STest {

    // Subclass that makes the protected method publicly accessible for testing
    private static class TestableSiftModelHandler extends SiftModelHandler {
        public Class<SiftModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableSiftModelHandler handler = new TestableSiftModelHandler();
        Class<SiftModel> supportedClass = handler.exposeGetSupportedModelClass();
        assertEquals("The supported model class should be SiftModel.class", SiftModel.class, supportedClass);
    }
}
