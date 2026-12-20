package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_handle_3_STest {

    // a simple custom shutdown hook used for the test
    public static class TestHook extends ShutdownHookBase {
        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mocks for ModelInterpretationContext and Context
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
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
        customModel.setClass(TestHook.class.getName());

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();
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
