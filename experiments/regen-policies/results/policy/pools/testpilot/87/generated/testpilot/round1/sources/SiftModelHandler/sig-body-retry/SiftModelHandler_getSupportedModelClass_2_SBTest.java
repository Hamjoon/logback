package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // SiftModelHandler requires a Context in its constructor.
        Context context = new ContextBase();

        // Create an anonymous concrete instance of the abstract handler.
        SiftModelHandler handler = new SiftModelHandler(context) {
            // No additional behaviour needed for this test.
        };

        // The method is protected, but we are in the same package, so it is accessible.
        Class<SiftModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                     SiftModel.class, supportedClass);
    }
}
