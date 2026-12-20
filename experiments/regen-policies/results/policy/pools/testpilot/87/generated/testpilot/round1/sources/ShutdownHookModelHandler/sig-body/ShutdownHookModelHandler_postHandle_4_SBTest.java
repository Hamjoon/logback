package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a real Context so that ContextUtil can store the hook.
        ContextBase context = new ContextBase();

        // The hook that the handler will try to register.
        ShutdownHook hook = new DefaultShutdownHook();

        // Instantiate the handler and inject the required fields.
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();
        // fields are package‑private/protected, so we can set them directly.
        handler.context = context;
        handler.hook = hook;
        handler.inError = false; // ensure normal flow

        // Mock ModelInterpretationContext to return the hook on peekObject().
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.peekObject()).thenReturn(hook);

        // Act ----------------------------------------------------------------
        Model model = new ShutdownHookModel(); // the actual model is irrelevant for this test
        handler.postHandle(mic, model);

        // Assert -------------------------------------------------------------
        // Verify that the handler popped the object from the stack.
        Mockito.verify(mic, Mockito.times(1)).popObject();

        // Verify that the hook was added to the context via ContextUtil.
        // ContextUtil.addOrReplaceShutdownHook stores the hook in the context's
        // shutdown hook list.  ContextBase exposes this list via getShutdownHookList().
        assertTrue("Shutdown hook should be registered in the context",
                context.getShutdownHookList().contains(hook));
    }
}
