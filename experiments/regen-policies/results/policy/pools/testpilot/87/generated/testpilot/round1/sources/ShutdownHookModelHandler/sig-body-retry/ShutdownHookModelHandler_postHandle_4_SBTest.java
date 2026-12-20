package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // a real Context so that ContextUtil can store the hook
        ContextBase context = new ContextBase();

        // the hook that the handler will try to register
        ShutdownHook hook = new DefaultShutdownHook();

        // the handler needs a Context in its constructor
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        // mock ModelInterpretationContext to return the hook on peekObject()
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.peekObject()).thenReturn(hook);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Model model = new ShutdownHookModel(); // model content is irrelevant for this test
        handler.postHandle(mic, model);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // verify that the handler popped the object from the stack
        Mockito.verify(mic, Mockito.times(1)).popObject();

        // verify that the hook was added to the context via ContextUtil
        List<ShutdownHook> hookList = ContextUtil.getShutdownHookList(context);
        assertTrue("Shutdown hook should be registered in the context", hookList.contains(hook));
    }
}
