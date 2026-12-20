package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method twice
        SiftModelHandler handler1 = SiftModelHandler.makeInstance(mockContext, mockIC);
        SiftModelHandler handler2 = SiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: basic contract checks
        assertNotNull("The first handler should not be null", handler1);
        assertNotNull("The second handler should not be null", handler2);
        assertThat("Handler should be an instance of SiftModelHandler", handler1, instanceOf(SiftModelHandler.class));
        assertNotSame("Each call should return a distinct instance", handler1, handler2);

        // Additional sanity check: the internal context field should be the one we passed
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler1);
            assertSame("The stored context must be the mockContext supplied", mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on ModelHandlerBase.context failed: " + e);
        }
    }
}
