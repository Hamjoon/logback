package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- common test fixtures -------------------------------------------------
        // mock Context (used only to construct ContextUtil – we do not need any behaviour)
        Context mockContext = Mockito.mock(Context.class);
        // a real shutdown hook instance – the handler will compare object identity
        ShutdownHook hook = new DefaultShutdownHook();

        // mock ModelInterpretationContext – we control peekObject / popObject behaviour
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // a dummy model (not used by the method body)
        Model dummyModel = Mockito.mock(Model.class);

        // instantiate the handler under test
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();

        // inject private fields via reflection (context, hook, inError)
        Field ctxField = ShutdownHookModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, mockContext);

        Field hookField = ShutdownHookModelHandler.class.getDeclaredField("hook");
        hookField.setAccessible(true);
        hookField.set(handler, hook);

        Field errorField = ShutdownHookModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.setBoolean(handler, false);

        // ----- 1) happy path – peekObject returns the same hook --------------------
        Mockito.when(mic.peekObject()).thenReturn(hook);

        // invoke the method
        handler.postHandle(mic, dummyModel);

        // verify that the handler asked the MIC to pop the object
        Mockito.verify(mic, Mockito.times(1)).popObject();

        // verify that no warning was added to the status manager
        StatusManager sm = handler.getStatusManager();
        List<Status> warnings = sm.getCopyOfStatusList();
        assertThat("No warning should be recorded for the happy path", warnings, empty());

        // reset interactions for the next scenario
        Mockito.reset(mic);
        // ----- 2) error path – peekObject returns a different object ---------------
        Object otherObject = new Object();
        Mockito.when(mic.peekObject()).thenReturn(otherObject);

        // invoke again
        handler.postHandle(mic, dummyModel);

        // popObject must NOT be called because the top‑of‑stack object is wrong
        Mockito.verify(mic, Mockito.never()).popObject();

        // a warning must have been added
        warnings = sm.getCopyOfStatusList();
        // the last status should be a warning containing the expected text
        assertThat("A warning should be recorded when the stack top is not the hook",
                warnings, hasItem(hasProperty("message", containsString(
                        "The object on the top the of the stack is not the hook object pushed earlier.")))));
    }
}
