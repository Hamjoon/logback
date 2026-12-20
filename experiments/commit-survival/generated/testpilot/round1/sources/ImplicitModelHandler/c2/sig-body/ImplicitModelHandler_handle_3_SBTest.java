package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_handle_3_SBTest {

    @Test
    public void testHandle_whenObjectStackIsEmpty_setsInErrorAndReturns() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the ModelInterpretationContext to report an empty object stack.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.isObjectStackEmpty()).thenReturn(true);

        // Mock an ImplicitModel – the concrete type is not used because the
        // handler returns before touching the model.
        ImplicitModel implicitModel = Mockito.mock(ImplicitModel.class);

        // Create a real handler instance and give it a dummy Context.
        ImplicitModelHandler handler = new ImplicitModelHandler();
        Context dummyContext = Mockito.mock(Context.class);
        handler.setContext(dummyContext); // ContextAwareBase provides this method.

        // Act ----------------------------------------------------------------
        handler.handle(mic, implicitModel);

        // Assert -------------------------------------------------------------
        // The handler should have set its private 'inError' flag to true.
        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertTrue("Handler should be in error state when object stack is empty", inError);

        // No further interactions with the ModelInterpretationContext should have
        // occurred (peekObject, pushObject, etc.).
        Mockito.verify(mic, Mockito.never()).peekObject();
        Mockito.verifyNoMoreInteractions(mic);
    }
}
