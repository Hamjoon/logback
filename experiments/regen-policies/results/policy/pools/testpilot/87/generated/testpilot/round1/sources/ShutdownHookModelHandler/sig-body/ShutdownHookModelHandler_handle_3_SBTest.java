package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // When any class name is imported, just return it unchanged
        Mockito.when(mic.getImport(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Create a ShutdownHookModel with no explicit class name (null)
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(null); // explicit null to trigger default handling

        // Mock a Context (real Context is fine but a mock keeps the test lightweight)
        Context context = Mockito.mock(Context.class);

        // Instantiate the handler and inject the mocked Context
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler();
        // The handler inherits a setContext method from its superclass
        handler.setContext(context);

        // Capture the object pushed onto the ModelInterpretationContext
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(mic).pushObject(pushCaptor.capture());

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- Assert --------------------------------------------------------
        // Verify that pushObject was called exactly once
        Mockito.verify(mic, Mockito.times(1)).pushObject(Mockito.any());

        // The captured object must be a ShutdownHookBase (specifically DefaultShutdownHook)
        Object pushed = pushCaptor.getValue();
        assertThat(pushed, instanceOf(ShutdownHookBase.class));
        assertThat(pushed, instanceOf(DefaultShutdownHook.class));

        // Verify that the created hook had its context set to the mock context
        ShutdownHookBase hook = (ShutdownHookBase) pushed;
        // The hook stores the context in a protected field; we can retrieve it via the public getter
        // (ShutdownHookBase implements the ContextAware interface, exposing getContext())
        assertThat(hook.getContext(), is(sameInstance(context)));
    }
}
