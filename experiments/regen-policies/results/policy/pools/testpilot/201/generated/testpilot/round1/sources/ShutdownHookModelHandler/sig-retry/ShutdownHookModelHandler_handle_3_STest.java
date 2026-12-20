package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_handle_3_STest {

    /**
     * Verifies that {@link ShutdownHookModelHandler#handle(ModelInterpretationContext, Model)}
     * registers the correct shutdown hook in the {@link Context}.
     *
     * <p>Two scenarios are exercised in a single test method:
     * <ul>
     *   <li>When the {@code <shutdownHook/>} element does **not** specify a class attribute,
     *       a {@link DefaultShutdownHook} must be created and stored under the key
     *       {@code "SHUTDOWN_HOOK"} (the constant is not present in the current Logback version).</li>
     *   <li>When a class attribute is supplied, the handler must instantiate that class,
     *       register it as the shutdown hook and ensure the instance receives the same
     *       {@link Context}.</li>
     * </ul>
     * </p>
     */
    @Test
    public void testHandle() throws Exception {
        // --------------------------------------------------------------------
        // 1. Default shutdown hook (no class attribute)
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ShutdownHookModel defaultModel = new ShutdownHookModel(); // no class set

        // the handler requires the Context in its constructor
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, defaultModel);

        Object storedHook = context.getObject("SHUTDOWN_HOOK");
        assertNotNull("A shutdown hook should have been stored in the context", storedHook);
        assertTrue("Stored hook should be a DefaultShutdownHook",
                storedHook instanceof DefaultShutdownHook);
        // the hook must hold a reference to the same context
        assertSame("DefaultShutdownHook must reference the same Context",
                context, ((DefaultShutdownHook) storedHook).getContext());

        // --------------------------------------------------------------------
        // 2. Custom shutdown hook (class attribute supplied)
        // --------------------------------------------------------------------
        // clear the previous hook
        context.removeObject("SHUTDOWN_HOOK");

        ShutdownHookModel customModel = new ShutdownHookModel();
        // the model uses the property name 'className' (setter: setClassName)
        customModel.setClassName(MyShutdownHook.class.getName());

        handler.handle(mic, customModel);

        Object customStoredHook = context.getObject("SHUTDOWN_HOOK");
        assertNotNull("Custom shutdown hook should have been stored", customStoredHook);
        assertTrue("Stored hook should be an instance of MyShutdownHook",
                customStoredHook instanceof MyShutdownHook);
        // verify that the custom hook received the same context
        assertSame("Custom hook must reference the same Context",
                context, ((MyShutdownHook) customStoredHook).getContext());
    }

    /**
     * Simple custom shutdown hook used for the test. Extending {@link ShutdownHookBase}
     * gives us a concrete implementation that already implements the {@link ShutdownHook}
     * contract and provides a {@code getContext()} accessor via {@link ch.qos.logback.core.spi.ContextAwareBase}.
     */
    public static class MyShutdownHook extends ShutdownHookBase {
        // ShutdownHookBase implements {@link Runnable} via the {@link ShutdownHook} interface,
        // so we need to provide a concrete run() method.
        @Override
        public void run() {
            // No operation needed for the test.
        }
    }
}
