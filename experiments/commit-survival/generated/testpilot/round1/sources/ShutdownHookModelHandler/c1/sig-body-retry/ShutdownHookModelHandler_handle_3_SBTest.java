package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext; // correct import
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Logback context (used only for injection into the hook)
        Context mockContext = Mockito.mock(Context.class);

        // create the handler and inject the mocked context via constructor
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);

        // mock the ModelInterpretationContext – we need getImport and pushObject
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // getImport should return the fully‑qualified class name unchanged
        Mockito.when(mic.getImport(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // mock the model that carries the class name attribute
        ShutdownHookModel model = Mockito.mock(ShutdownHookModel.class);
        // use the default shutdown‑hook implementation class name
        String defaultHookClass = "ch.qos.logback.core.hook.DefaultShutdownHook";
        Mockito.when(model.getClassName()).thenReturn(defaultHookClass);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        // capture the object that the handler pushed onto the MIC stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).pushObject(captor.capture());

        Object pushed = captor.getValue();
        // it must be a ShutdownHookBase (the concrete type is DefaultShutdownHook)
        assertThat(pushed, instanceOf(ShutdownHookBase.class));

        // the hook's context must be the one we supplied
        ShutdownHookBase hook = (ShutdownHookBase) pushed;
        assertSame("Hook should have received the handler's context", mockContext, hook.getContext());
    }
}
