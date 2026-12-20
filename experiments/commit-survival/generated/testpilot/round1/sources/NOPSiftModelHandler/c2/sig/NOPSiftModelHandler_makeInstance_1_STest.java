package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class NOPSiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: basic contract – non‑null and correct type
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned object should be a NOPSiftModelHandler", handler, instanceOf(NOPSiftModelHandler.class));

        // Assert: the handler should have received the supplied Context and ModelInterpretationContext
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object ctxValue = ctxField.get(handler);
            assertSame("Context should be stored in the handler", mockContext, ctxValue);

            java.lang.reflect.Field icField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
            icField.setAccessible(true);
            Object icValue = icField.get(handler);
            assertSame("ModelInterpretationContext should be stored in the handler", mockIC, icValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying internal state: " + e);
        }
    }
}
