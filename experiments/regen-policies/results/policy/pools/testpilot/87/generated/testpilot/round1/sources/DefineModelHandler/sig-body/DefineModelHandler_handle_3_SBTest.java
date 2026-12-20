package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_handle_3_SBTest {

    /**
     * A minimal {@link PropertyDefiner} implementation used only for the purpose of this test.
     */
    public static class DummyDefiner implements PropertyDefiner {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public String getPropertyValue() {
            return "dummy";
        }

        // LifeCycle methods – not used in the test but required by the interface hierarchy
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the surrounding Logback infrastructure
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        // the import mechanism simply returns the class name unchanged
        when(mockInterpretationContext.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // mock the DefineModel (the Model passed to the handler)
        DefineModel mockDefineModel = mock(DefineModel.class);
        when(mockDefineModel.getName()).thenReturn("myProperty");
        when(mockDefineModel.getScopeStr()).thenReturn("context"); // any valid scope string
        when(mockDefineModel.getClassName()).thenReturn(DummyDefiner.class.getName());
        when(mockDefineModel.getTag()).thenReturn("define");
        when(mockDefineModel.getLineNumber()).thenReturn(42);

        // instantiate the handler and inject the mocked Context
        DefineModelHandler handler = new DefineModelHandler();
        // the field 'context' is protected in the real class; set it via reflection
        java.lang.reflect.Field ctxField = DefineModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, mockContext);

        // ----- act -----------------------------------------------------------
        handler.handle(mockInterpretationContext, mockDefineModel);

        // ----- assert ---------------------------------------------------------
        // capture the object that was pushed onto the interpretation context stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockInterpretationContext, times(1)).pushObject(pushCaptor.capture());

        Object pushed = pushCaptor.getValue();
        assertTrue("Pushed object should be an instance of DummyDefiner", pushed instanceof DummyDefiner);
        DummyDefiner definer = (DummyDefiner) pushed;

        // the definer must have received the same Context that we injected into the handler
        assertSame("Definer's context must be the mock context", mockContext, definer.getContext());

        // verify that the scope string was correctly parsed (no exception means success)
        // we can also assert that the handler stored the correct scope internally,
        // but the field is private; the absence of an exception is sufficient for this test.
    }
}
