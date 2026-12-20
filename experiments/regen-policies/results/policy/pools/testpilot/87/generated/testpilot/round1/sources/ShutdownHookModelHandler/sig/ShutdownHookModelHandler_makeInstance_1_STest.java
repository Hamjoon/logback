package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ModelHandlerBase;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ShutdownHookModelHandler_makeInstance_1_STest {

    /**
     * Verifies that {@code makeInstance} creates a {@link ShutdownHookModelHandler},
     * registers a {@link DefaultShutdownHook} when none is present, and
     * preserves an already‑registered shutdown hook.
     */
    @Test
    public void testMakeInstance() throws IncompatibleClassException, DynamicClassLoadingException {
        // --------------------------------------------------------------------
        // 1. Prepare a fresh Context with no shutdown hook registered.
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        assertNull("pre‑condition: no shutdown hook should be present",
                ContextUtil.getShutdownHook(context));

        // --------------------------------------------------------------------
        // 2. Call makeInstance – it should create the handler and register the
        //    default shutdown hook.
        // --------------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(context, mic);

        // --------------------------------------------------------------------
        // 3. Basic assertions about the returned handler.
        // --------------------------------------------------------------------
        assertNotNull("handler must not be null", handler);
        assertTrue("handler must be a ShutdownHookModelHandler",
                handler instanceof ShutdownHookModelHandler);

        // --------------------------------------------------------------------
        // 4. Verify that a DefaultShutdownHook has been registered.
        // --------------------------------------------------------------------
        ShutdownHook registeredHook = ContextUtil.getShutdownHook(context);
        assertNotNull("a shutdown hook must have been registered", registeredHook);
        assertTrue("registered hook should be a DefaultShutdownHook",
                registeredHook instanceof DefaultShutdownHook);
        assertSame("the hook must hold the same context", context, registeredHook.getContext());

        // --------------------------------------------------------------------
        // 5. Now register a custom hook *before* calling makeInstance again and
        //    ensure that makeInstance does NOT replace it.
        // --------------------------------------------------------------------
        // custom hook implementation
        class TestHook extends ShutdownHookBase {
            TestHook(Context ctx) { setContext(ctx); }
        }
        TestHook customHook = new TestHook(context);
        ContextUtil.registerShutdownHook(context, customHook);

        // sanity check
        assertSame("custom hook must be the one registered", customHook,
                ContextUtil.getShutdownHook(context));

        // invoke makeInstance a second time
        ModelHandlerBase secondHandler = ShutdownHookModelHandler.makeInstance(context, mic);
        assertNotNull(secondHandler);
        assertTrue(secondHandler instanceof ShutdownHookModelHandler);

        // the custom hook must still be present
        ShutdownHook afterSecondCall = ContextUtil.getShutdownHook(context);
        assertSame("makeInstance must not replace an existing shutdown hook",
                customHook, afterSecondCall);
    }
}
