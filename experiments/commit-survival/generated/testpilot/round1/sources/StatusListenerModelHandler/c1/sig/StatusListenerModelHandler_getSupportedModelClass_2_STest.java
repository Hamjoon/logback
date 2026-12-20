package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link StatusListenerModelHandler#getSupportedModelClass()}.
 */
public class StatusListenerModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Create a mock that calls real methods. The mock does not need a real Context because
        // we are only invoking the protected getSupportedModelClass() method, which does not
        // depend on any instance state.
        StatusListenerModelHandler handler = Mockito.mock(StatusListenerModelHandler.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the protected method (accessible because the test resides in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel", StatusListenerModel.class, supportedClass);
    }
}
