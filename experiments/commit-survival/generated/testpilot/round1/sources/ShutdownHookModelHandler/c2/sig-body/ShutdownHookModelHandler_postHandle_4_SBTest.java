package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandler_postHandle_4_SBTest {

    /**
     * Tests {@link ShutdownHookModelHandler#postHandle(ModelInterpretationContext, Model)} for the two
     * possible execution paths:
     * <ul>
     *   <li>the object on the stack is the expected {@code ShutdownHookBase} instance – the handler should
     *       register a shutdown‑hook thread, store it in the context and pop the object;</li>
     *   <li>the object on the stack is *not* the expected instance – the handler should emit a warning and
     *       leave the stack untouched.</li>
     * </ul>
     */
    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare common test fixtures
        // -----------------------------------------------------------------
        // a) a mock ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // b) a mock Context that will receive the shutdown‑hook thread
        Context ctx = Mockito.mock(Context.class);
        // c) a concrete ShutdownHookBase instance (DefaultShutdownHook works fine)
        ShutdownHookBase hook = new DefaultShutdownHook();

        // -----------------------------------------------------------------
        // 2. Create a testable handler that records calls to addInfo / addWarn
        // -----------------------------------------------------------------
        class TestableShutdownHookModelHandler extends ShutdownHookModelHandler {
            String warnMessage;
            String infoMessage;

            @Override
            protected void addWarn(String msg) {
                this.warnMessage = msg;
            }

            @Override
            protected void addInfo(String msg) {
                this.infoMessage = msg;
            }
        }
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler();

        // -----------------------------------------------------------------
        // 3. Inject the private/protected fields via reflection
        // -----------------------------------------------------------------
        // field: protected ShutdownHookBase hook;
        Field hookField = ShutdownHookModelHandler.class.getDeclaredField("hook");
        hookField.setAccessible(true);
        hookField.set(handler, hook);

        // field: protected Context context;
        Field ctxField = ShutdownHookModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, ctx);

        // -----------------------------------------------------------------
        // 4. Scenario A – the object on the stack *is* the hook
        // -----------------------------------------------------------------
        Mockito.when(mic.peekObject()).thenReturn(hook);

        // invoke the method under test
        handler.postHandle(mic, Mockito.mock(Model.class));

        // a) no warning should have been emitted
        assertThat(handler.warnMessage, nullValue());

        // b) an info message about registering the hook should be present
        assertThat(handler.infoMessage, containsString("Registering shutdown hook"));

        // c) the handler must have stored a Thread in the context
        Mockito.verify(ctx).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), Mockito.argThat(arg -> {
            // the argument must be a Thread whose Runnable is the hook we supplied
            return arg instanceof Thread && ((Thread) arg).getTarget() == hook;
        }));

        // d) the handler must have popped the object from the stack
        Mockito.verify(mic).popObject();

        // -----------------------------------------------------------------
        // 5. Scenario B – the object on the stack is *not* the hook
        // -----------------------------------------------------------------
        // reset interactions on the mocks
        Mockito.reset(mic, ctx);
        // make peekObject return a different object
        Object other = new Object();
        Mockito.when(mic.peekObject()).thenReturn(other);
        // clear previously recorded messages
        handler.warnMessage = null;
        handler.infoMessage = null;

        // invoke again
        handler.postHandle(mic, Mockito.mock(Model.class));

        // a) a warning must have been recorded
        assertThat(handler.warnMessage, containsString("The object on the top the of the stack is not the hook object"));

        // b) no info message should have been recorded
        assertThat(handler.infoMessage, nullValue());

        // c) the context must NOT have been asked to store a thread
        Mockito.verify(ctx, Mockito.never()).putObject(Mockito.anyString(), Mockito.any());

        // d) the stack must NOT have been popped
        Mockito.verify(mic, Mockito.never()).popObject();
    }
}
