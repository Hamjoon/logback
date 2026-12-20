package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act – invoke the static factory method
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockIc);

        // Assert – a non‑null handler of the correct concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertEquals("Handler should be an InsertFromJNDIModelHandler",
                InsertFromJNDIModelHandler.class, handler.getClass());

        // Verify that the handler kept a reference to the supplied Context
        Field contextField = handler.getClass().getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler must store the supplied Context", mockContext, storedContext);

        // Verify that the handler kept a reference to the supplied ModelInterpretationContext
        // The field name in ModelHandlerBase is “ic”. If the implementation changes, the test
        // will fail, which is appropriate because the contract of makeInstance includes
        // preserving the supplied ic.
        Field icField = handler.getClass().getSuperclass().getDeclaredField("ic");
        icField.setAccessible(true);
        Object storedIc = icField.get(handler);
        assertSame("Handler must store the supplied ModelInterpretationContext", mockIc, storedIc);
    }
}
