package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_handle_3_SBTest {

    @Test
    public void testHandle_whenObjectStackEmpty_setsInError() throws Exception {
        // Arrange
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.isObjectStackEmpty()).thenReturn(true);

        ImplicitModel implicitModel = Mockito.mock(ImplicitModel.class);

        ImplicitModelHandler handler = new ImplicitModelHandler();
        // the handler expects a Context; a mock is sufficient for this test
        Context mockContext = Mockito.mock(Context.class);
        // most implementations of ModelHandlerBase expose setContext; if not, we fall back to reflection
        try {
            handler.setContext(mockContext);
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // use reflection as a safety‑net
            Field ctxField = ImplicitModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(handler, mockContext);
        }

        // Act
        handler.handle(mic, implicitModel);

        // Assert – the private flag `inError` must be true
        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertTrue("Handler should be in error state when object stack is empty", inError);

        // Verify that no further interaction with the interpretation context occurred
        Mockito.verify(mic, Mockito.never()).peekObject();
        Mockito.verifyNoMoreInteractions(mic);
    }
}
