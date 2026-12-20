package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_handle_3_STest {

    /**
     * Simple custom shutdown hook used for the test.
     * {@link ShutdownHookBase} implements {@link Runnable}, therefore we must
     * provide an implementation of {@code run()}.
     */
    public static class TestHook extends ShutdownHookBase {
        @Override
        public void run() {
            // no‑op – the hook does nothing
        }

        @Override
        public void stop() {
            // no‑op – the hook does nothing on stop
        }
    }

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock / spy for ModelInterpretationContext and a real ContextBase
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ContextBase context = Mockito.spy(new ContextBase());
        Mockito.when(mic.getContext()).thenReturn(context);

        // Capture the ShutdownHook instances that the handler registers
        List<ShutdownHook> addedHooks = new ArrayList<>();
        Mockito.doAnswer(invocation -> {
            addedHooks.add((ShutdownHook) invocation.getArgument(0));
            return null;
        }).when(context).addShutdownHook(Mockito.any(ShutdownHook.class));

        // -----------------------------------------------------------------
        // Act – custom class attribute
        // -----------------------------------------------------------------
        ShutdownHookModel customModel = new ShutdownHookModel();
        // the generated model uses the property name “clazz” (not “class”)
        customModel.setClazz(TestHook.class.getName());

        // the handler needs the Context instance in its constructor
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, customModel);

        // -----------------------------------------------------------------
        // Assert – custom hook was instantiated and added
        // -----------------------------------------------------------------
        assertEquals("Exactly one hook should have been added", 1, addedHooks.size());
        assertTrue("Added hook should be an instance of TestHook",
                addedHooks.get(0) instanceof TestHook);

        // -----------------------------------------------------------------
        // Act – default case (no class attribute)
        // -----------------------------------------------------------------
        addedHooks.clear(); // reset capture list
        ShutdownHookModel defaultModel = new ShutdownHookModel(); // no class set
        handler.handle(mic, defaultModel);

        // -----------------------------------------------------------------
        // Assert – default hook was used
        // -----------------------------------------------------------------
        assertEquals("Exactly one hook should have been added for default case", 1, addedHooks.size());
        assertTrue("Added hook should be an instance of DefaultShutdownHook",
                addedHooks.get(0) instanceof DefaultShutdownHook);
    }
}
