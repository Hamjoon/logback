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
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookModelHandler_postHandle_4_STest {

    /**
     * Verifies that {@link ShutdownHookModelHandler#postHandle(ModelInterpretationContext, Model)}
     * correctly creates and registers a shutdown hook.
     *
     * <p>Two scenarios are exercised in a single test method:
     *
     * <ul>
     *   <li>When the {@code <shutdownHook>} element does not specify a {@code class}
     *       attribute, a {@link DefaultShutdownHook} must be instantiated and stored.</li>
     *   <li>When a custom class name is supplied, the handler must instantiate that class
     *       (which must extend {@link ShutdownHookBase}) and store it.</li>
     * </ul>
     *
     * <p>The test uses a real {@link ContextBase} (instead of a mock) to avoid dealing with
     * the internal object map of the context. The {@link ModelInterpretationContext} is mocked
     * only to return this concrete context via {@code getContext()}.
     */
    @Test
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------------
        // 1) No class attribute -> DefaultShutdownHook is created
        // --------------------------------------------------------------------
        ContextBase context1 = new ContextBase();
        ModelInterpretationContext mic1 = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic1.getContext()).thenReturn(context1);

        ShutdownHookModel model1 = new ShutdownHookModel(); // no class attribute set

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();
        handler.postHandle(mic1, model1);

        @SuppressWarnings("unchecked")
        List<ShutdownHook> list1 = (List<ShutdownHook>) context1.getObject(CoreConstants.SHUTDOWN_HOOK_LIST);
        assertNotNull("Shutdown hook list should have been created", list1);
        assertEquals("Exactly one shutdown hook should be registered", 1, list1.size());

        ShutdownHook hook1 = list1.get(0);
        assertTrue("Hook should be a DefaultShutdownHook", hook1 instanceof DefaultShutdownHook);
        // verify that the hook received the same context
        assertSame("Context should be set on the hook", context1, ((ShutdownHookBase) hook1).getContext());

        // --------------------------------------------------------------------
        // 2) Custom class attribute -> custom hook is instantiated
        // --------------------------------------------------------------------
        ContextBase context2 = new ContextBase();
        ModelInterpretationContext mic2 = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic2.getContext()).thenReturn(context2);

        // define a simple custom shutdown hook for the test
        class TestHook extends ShutdownHookBase {
            // no‑arg constructor required by the handler
        }

        ShutdownHookModel model2 = new ShutdownHookModel();
        model2.setClass(TestHook.class.getName()); // specify custom class

        handler.postHandle(mic2, model2);

        @SuppressWarnings("unchecked")
        List<ShutdownHook> list2 = (List<ShutdownHook>) context2.getObject(CoreConstants.SHUTDOWN_HOOK_LIST);
        assertNotNull("Shutdown hook list should have been created for custom hook", list2);
        assertEquals("Exactly one shutdown hook should be registered for custom hook", 1, list2.size());

        ShutdownHook hook2 = list2.get(0);
        assertTrue("Hook should be an instance of the custom TestHook", hook2 instanceof TestHook);
        assertSame("Context should be set on the custom hook", context2, ((ShutdownHookBase) hook2).getContext());
    }
}
