package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link ShutdownHookModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class ShutdownHookModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@code postHandle} registers a shutdown hook in the supplied
     * {@link Context}. When the {@code class} attribute is omitted the default
     * {@link DefaultShutdownHook} is used; when the attribute is present a custom
     * hook is instantiated and registered.
     */
    @Test
    public void testPostHandle() throws Exception {
        // ----- 1. Prepare a real Context (ContextBase) -----
        ContextBase context = new ContextBase();

        // ----- 2. Prepare a ModelInterpretationContext -----
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);

        // ----- 3. Test default behaviour (no class attribute) -----
        ShutdownHookModel defaultModel = new ShutdownHookModel(); // no class set
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();

        handler.postHandle(mic, defaultModel);

        // The context should now contain exactly one shutdown hook of type DefaultShutdownHook
        assertThat(context.getShutdownHooks(), Matchers.hasSize(1));
        ShutdownHook defaultHook = context.getShutdownHooks().get(0);
        assertTrue("Expected a DefaultShutdownHook", defaultHook instanceof DefaultShutdownHook);

        // ----- 4. Test custom class attribute handling -----
        // Define a simple custom shutdown hook as a static inner class
        class CustomHook extends ShutdownHookBase {
            @Override
            public void stop() {
                // no‑op for test
            }
        }

        // Create a model that points to the custom hook class
        ShutdownHookModel customModel = new ShutdownHookModel();
        customModel.setClass(CustomHook.class.getName());

        // Use a fresh context to avoid interference with the previous hook
        ContextBase customContext = new ContextBase();
        ModelInterpretationContext customMic = new ModelInterpretationContext(customContext, null);

        handler.postHandle(customMic, customModel);

        // The custom context should now contain exactly one shutdown hook of type CustomHook
        assertThat(customContext.getShutdownHooks(), Matchers.hasSize(1));
        ShutdownHook customHook = customContext.getShutdownHooks().get(0);
        assertTrue("Expected a CustomHook", customHook.getClass().getName().equals(CustomHook.class.getName()));
    }
}
