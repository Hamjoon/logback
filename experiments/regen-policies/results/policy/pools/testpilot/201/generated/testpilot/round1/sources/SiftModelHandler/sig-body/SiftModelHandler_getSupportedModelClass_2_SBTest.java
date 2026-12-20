package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // SiftModelHandler is in the same package, so its protected method is accessible here.
        SiftModelHandler handler = new SiftModelHandler();

        Class<SiftModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, supportedClass);
    }
}
