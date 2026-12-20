package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelHandler_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // The constructor of ImplicitModelHandler requires a Context and a BeanDescriptionCache.
        // For this test we can safely pass nulls because getSupportedModelClass() does not use them.
        Context dummyContext = null;
        BeanDescriptionCache dummyCache = null;

        // Create an anonymous concrete subclass of ImplicitModelHandler with the required constructor arguments.
        ImplicitModelHandler handler = new ImplicitModelHandler(dummyContext, dummyCache) {
            // No additional implementation needed for this test.
        };

        // Invoke the protected method (accessible because the test class is in the same package).
        Class<? extends ImplicitModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly ImplicitModel.class.
        assertEquals("The supported model class should be ImplicitModel.class",
                     ImplicitModel.class, supportedClass);
    }
}
