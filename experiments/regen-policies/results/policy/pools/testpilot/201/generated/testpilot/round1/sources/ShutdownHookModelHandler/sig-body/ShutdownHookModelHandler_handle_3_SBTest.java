package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ShutdownHookModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // Mock the required collaborators
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // mic.getImport should return the class name unchanged
        when(mic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Create a ShutdownHookModel with no className to trigger the default
        ShutdownHookModel shutdownHookModel = new ShutdownHookModel();
        shutdownHookModel.setClassName(null);   // or "" – both are treated as empty

        // Instantiate the handler and inject the mocked Context
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();
        // Most ModelHandler implementations expose a setContext method (inherited from
        // ContextAwareBase). If not, reflection could be used, but the public API provides it.
        handler.setContext(mockContext);

        // Execute the method under test
        handler.handle(mic, shutdownHookModel);

        // Capture the object that was pushed onto the ModelInterpretationContext stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mic).pushObject(captor.capture());
        Object pushed = captor.getValue();

        // Verify that the pushed object is a ShutdownHookBase (the default implementation)
        assertTrue("Pushed object should be a ShutdownHookBase", pushed instanceof ShutdownHookBase);
        assertTrue("Pushed object should be a DefaultShutdownHook", pushed instanceof DefaultShutdownHook);

        // Verify that the handler set the Context on the instantiated hook
        ShutdownHookBase hook = (ShutdownHookBase) pushed;
        assertSame("The hook's context should be the mock context", mockContext, hook.getContext());
    }
}
