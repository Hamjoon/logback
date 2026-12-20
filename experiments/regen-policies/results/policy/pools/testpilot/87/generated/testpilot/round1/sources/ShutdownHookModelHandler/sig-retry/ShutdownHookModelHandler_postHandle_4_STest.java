package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link ShutdownHookModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
public class ShutdownHookModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        /* -------------------------------------------------
         * 1. Default shutdown hook (no class attribute)
         * ------------------------------------------------- */
        ContextBase defaultContext = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(defaultContext, null);
        ShutdownHookModel defaultModel = new ShutdownHookModel(); // no class set

        // the handler requires a Context in its constructor
        ShutdownHookModelHandler defaultHandler = new ShutdownHookModelHandler(defaultContext);
        defaultHandler.postHandle(mic, defaultModel);

        // ContextBase exposes the registered hooks via getShutdownHookList()
        List<ShutdownHook> defaultHooks = defaultContext.getShutdownHookList();
        assertThat(defaultHooks, Matchers.hasSize(1));
        ShutdownHook defaultHook = defaultHooks.get(0);
        assertTrue("Expected a DefaultShutdownHook", defaultHook instanceof DefaultShutdownHook);

        /* -------------------------------------------------
         * 2. Custom shutdown hook (class attribute supplied)
         * ------------------------------------------------- */
        // a minimal custom hook – must implement the abstract run() method
        class CustomHook extends ShutdownHookBase {
            @Override
            public void run() {
                // no‑op for the test
            }

            @Override
            public void stop() {
                // no‑op for the test
            }
        }

        // the model uses the attribute name “class”; the Java setter is setClassName()
        ShutdownHookModel customModel = new ShutdownHookModel();
        customModel.setClassName(CustomHook.class.getName());

        ContextBase customContext = new ContextBase();
        ModelInterpretationContext customMic = new ModelInterpretationContext(customContext, null);
        ShutdownHookModelHandler customHandler = new ShutdownHookModelHandler(customContext);
        customHandler.postHandle(customMic, customModel);

        List<ShutdownHook> customHooks = customContext.getShutdownHookList();
        assertThat(customHooks, Matchers.hasSize(1));
        ShutdownHook customHook = customHooks.get(0);
        assertEquals("Expected a CustomHook",
                CustomHook.class.getName(),
                customHook.getClass().getName());
    }
}
