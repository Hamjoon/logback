package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.NOPSiftModelHandler;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler();
        Class<?> supportedClass = handler.getSupportedModelClass();
        assertEquals(SiftModel.class, supportedClass);
    }
}
