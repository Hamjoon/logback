package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#getSupportedModelClass()}.
 */
public class ImplicitModelHandler_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Create a mock of the abstract handler that calls real methods.
        ImplicitModelHandler handler = Mockito.mock(ImplicitModelHandler.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the protected method (accessible because the test resides in the same package).
        Class<? extends ImplicitModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the method returns the expected class.
        assertEquals("The supported model class should be ImplicitModel.class",
                ImplicitModel.class, supportedClass);
    }
}
