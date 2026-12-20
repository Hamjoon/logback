package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ThenModelHandler#getSupportedModelClass()}.
 */
public class ThenModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method accessible.
     */
    private static class TestableThenModelHandler extends ThenModelHandler {
        TestableThenModelHandler(Context context) {
            super(context);
        }

        Class<ThenModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the handler and invoke the method under test
        TestableThenModelHandler handler = new TestableThenModelHandler(mockContext);
        Class<ThenModel> supportedClass = handler.exposeGetSupportedModelClass();

        // Assert: the handler should report ThenModel.class as the supported model class
        assertEquals(ThenModel.class, supportedClass);
    }
}
