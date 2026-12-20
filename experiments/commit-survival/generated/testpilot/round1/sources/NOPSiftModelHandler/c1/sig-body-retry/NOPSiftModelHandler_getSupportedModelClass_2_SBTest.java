package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // NOPSiftModelHandler requires a Context instance; use the standard ContextBase implementation.
        Context context = new ContextBase();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();
        assertEquals(SiftModel.class, supportedClass);
    }
}
