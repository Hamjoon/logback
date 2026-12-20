package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_handle_3_SBTest {

    /**
     * Simple {@link PropertyDefiner} implementation used for the successful‑path test.
     * Implements all {@link ch.qos.logback.core.spi.ContextAware} methods with no‑op
     * bodies so that the class can be instantiated.
     */
    public static class DummyDefiner implements PropertyDefiner {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public String getPropertyValue() {
            return "dummy";
        }

        // ----- ContextAware no‑op implementations -----
        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange ---------------------------------------------------------
        String propertyName = "myProp";
        String className = DummyDefiner.class.getName();
        String scopeStr = "local";

        // mock the DefineModel (which also implements Model)
        DefineModel defineModel = mock(DefineModel.class);
        when(defineModel.getName()).thenReturn(propertyName);
        when(defineModel.getScopeStr()).thenReturn(scopeStr);
        when(defineModel.getClassName()).thenReturn(className);
        // values used only for error‑message construction – they are not exercised here
        when(defineModel.getTag()).thenReturn("define");
        when(defineModel.getLineNumber()).thenReturn(42);

        // mock the interpretation context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // no import rewriting – return the class name unchanged
        when(mic.getImport(className)).thenReturn(className);

        // mock the Logback context that will be injected into the definer
        Context context = mock(Context.class);

        // create the handler under test and inject the mocked Context via constructor
        DefineModelHandler handler = new DefineModelHandler(context);

        // ----- act -------------------------------------------------------------
        handler.handle(mic, defineModel);

        // ----- assert ----------------------------------------------------------
        // capture the object that the handler pushed onto the interpretation stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mic).pushObject(captor.capture());
        Object pushed = captor.getValue();

        assertTrue("The pushed object should implement PropertyDefiner", pushed instanceof PropertyDefiner);
        assertTrue("The pushed object should be an instance of DummyDefiner", pushed instanceof DummyDefiner);

        DummyDefiner definer = (DummyDefiner) pushed;
        // the handler must have called setContext on the newly created definer
        assertSame("DummyDefiner must receive the same Context that the handler was given",
                context, definer.getContext());
    }
}
