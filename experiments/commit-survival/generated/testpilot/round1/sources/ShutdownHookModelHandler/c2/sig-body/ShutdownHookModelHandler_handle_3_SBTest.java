package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // When getImport is called, just return the same string (no import translation needed)
        Mockito.when(mic.getImport(Mockito.anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock a ShutdownHookModel with a null/empty class name
        ShutdownHookModel model = Mockito.mock(ShutdownHookModel.class);
        Mockito.when(model.getClassName()).thenReturn(null); // triggers default handling

        // Mock a Context (the handler will set this on the instantiated hook)
        Context context = Mockito.mock(Context.class);

        // Create the handler and inject the mocked Context via reflection
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();
        Field ctxField = ShutdownHookModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, context);

        // Invoke the method under test
        handler.handle(mic, model);

        // Capture the object that was pushed onto the interpretation context stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).pushObject(captor.capture());
        Object pushed = captor.getValue();

        // Verify that the pushed object is a DefaultShutdownHook (which extends ShutdownHookBase)
        assertTrue("Pushed object should be a DefaultShutdownHook", pushed instanceof DefaultShutdownHook);
        ShutdownHookBase hook = (ShutdownHookBase) pushed;

        // Verify that the hook's context was set to the mocked Context
        Field hookCtxField = ShutdownHookBase.class.getDeclaredField("context");
        hookCtxField.setAccessible(true);
        Object storedContext = hookCtxField.get(hook);
        assertSame("Shutdown hook should have the same context that was injected", context, storedContext);

        // Verify that the handler did not go into error state
        Field inErrorField = ShutdownHookModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertFalse("Handler should not be in error state after successful handling", inError);
    }
}
