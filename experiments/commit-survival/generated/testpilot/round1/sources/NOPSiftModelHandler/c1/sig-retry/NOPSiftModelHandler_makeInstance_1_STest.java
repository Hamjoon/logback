package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class NOPSiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: a non‑null instance of the correct type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned object should be a NOPSiftModelHandler", handler, instanceOf(NOPSiftModelHandler.class));

        // Assert: the internal 'context' field (declared in ContextAwareBase) is correctly initialised
        Field ctxField = ContextAwareBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object actualContext = ctxField.get(handler);
        assertSame("Context field should be the mock passed to makeInstance", mockContext, actualContext);

        // Assert: the internal 'interpretationContext' field (declared in ModelHandlerBase) is correctly initialised
        Field icField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIC = icField.get(handler);
        assertSame("InterpretationContext field should be the mock passed to makeInstance", mockIC, actualIC);
    }
}
