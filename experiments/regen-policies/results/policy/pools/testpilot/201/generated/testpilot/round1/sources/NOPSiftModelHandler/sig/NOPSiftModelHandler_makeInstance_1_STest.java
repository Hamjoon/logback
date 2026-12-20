package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NOPSiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler is non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of NOPSiftModelHandler",
                handler instanceof NOPSiftModelHandler);

        // Verify that the internal fields have been set correctly using reflection
        try {
            java.lang.reflect.Field contextField = ModelHandlerBase.class.getDeclaredField("context");
            contextField.setAccessible(true);
            Object actualContext = contextField.get(handler);
            assertSame("Context field should be the mock passed to makeInstance", mockContext, actualContext);

            java.lang.reflect.Field icField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
            icField.setAccessible(true);
            Object actualIc = icField.get(handler);
            assertSame("InterpretationContext field should be the mock passed to makeInstance", mockIc, actualIc);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying internal state: " + e);
        }
    }
}
