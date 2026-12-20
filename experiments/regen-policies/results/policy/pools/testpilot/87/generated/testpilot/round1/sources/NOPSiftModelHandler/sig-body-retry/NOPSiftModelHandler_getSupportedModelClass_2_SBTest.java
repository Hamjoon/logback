package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.NOPContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Simple subclass that exposes the protected {@code getSupportedModelClass}
     * method as a public one for testing purposes.
     */
    private static class ExposedNOPSiftModelHandler extends NOPSiftModelHandler {
        public ExposedNOPSiftModelHandler(Context context) {
            super(context);
        }

        public Class<SiftModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Use the no‑op implementation of Context provided by Logback
        Context nopContext = new NOPContext();

        ExposedNOPSiftModelHandler handler = new ExposedNOPSiftModelHandler(nopContext);
        Class<SiftModel> result = handler.exposeGetSupportedModelClass();

        assertEquals("The supported model class should be SiftModel.class",
                     SiftModel.class, result);
    }
}
