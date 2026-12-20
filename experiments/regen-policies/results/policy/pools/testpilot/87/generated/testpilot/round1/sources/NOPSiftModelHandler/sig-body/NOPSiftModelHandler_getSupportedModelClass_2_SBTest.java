package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Simple subclass that exposes the protected {@code getSupportedModelClass}
     * method as a public one for testing purposes.
     */
    private static class ExposedNOPSiftModelHandler extends NOPSiftModelHandler {
        public Class<SiftModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        ExposedNOPSiftModelHandler handler = new ExposedNOPSiftModelHandler();
        Class<SiftModel> result = handler.exposeGetSupportedModelClass();
        assertEquals("The supported model class should be SiftModel.class", SiftModel.class, result);
    }
}
