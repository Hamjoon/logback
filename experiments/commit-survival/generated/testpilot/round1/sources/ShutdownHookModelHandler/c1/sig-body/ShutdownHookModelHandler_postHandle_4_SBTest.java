package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context – we only need getName() and putObject()
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getName()).thenReturn("testContext");

        // create the handler (most handlers have a Context‑taking ctor)
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        // create a concrete ShutdownHook instance that the handler will compare against
        ShutdownHookBase hook = new DefaultShutdownHook(context);

        // inject the hook into the handler (private field)
        Field hookField = ShutdownHookModelHandler.class.getDeclaredField("hook");
        hookField.setAccessible(true);
        hookField.set(handler, hook);

        // make sure the handler is not in error state
        Field inErrorField = ShutdownHookModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // mock ModelInterpretationContext – peekObject() must return the same hook
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.peekObject()).thenReturn(hook);

        // a dummy Model – not used by postHandle
        Model dummyModel = Mockito.mock(Model.class);

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, dummyModel);

        // ----- assert --------------------------------------------------------
        // verify that the object stack was popped
        Mockito.verify(mic).popObject();

        // capture the object stored in the context
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context).putObject(keyCaptor.capture(), valueCaptor.capture());

        assertEquals(CoreConstants.SHUTDOWN_HOOK_THREAD, keyCaptor.getValue());

        Object stored = valueCaptor.getValue();
        assertTrue("Stored object should be a Thread", stored instanceof Thread);
        Thread hookThread = (Thread) stored;

        // thread name must contain the context name
        assertThat(hookThread.getName(), containsString("testContext"));

        // the thread's target (the Runnable) must be the same hook we supplied
        Field targetField = Thread.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(hookThread);
        assertSame("Thread's runnable should be the hook", hook, target);
    }
}
