package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_SDTest {

    /**
     * Simple {@link PropertyDefiner} implementation used for the test.
     * It returns a constant value and implements {@link LifeCycle} so that
     * {@code DefineModelHandler#postHandle} can start it without error.
     */
    public static class SimplePropertyDefiner extends ch.qos.logback.core.spi.ContextAwareBase
            implements PropertyDefiner, LifeCycle {

        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String getPropertyValue() {
            return "simpleValue";
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the interpretation context hierarchy
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(mic.getInterpretationContext()).thenReturn(ic);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        // build a DefineModel that points to our SimplePropertyDefiner
        DefineModel define = new DefineModel();
        define.setName("myProp");
        define.setClassName(SimplePropertyDefiner.class.getName());
        define.setScope(ActionUtil.Scope.LOCAL.toString().toLowerCase()); // "local"

        // handler under test
        DefineModelHandler handler = new DefineModelHandler();

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, define);

        // ----- assert --------------------------------------------------------
        // For a LOCAL scope the property should be added to the InterpretationContext
        Mockito.verify(ic).addSubstitutionProperty("myProp", "simpleValue");
        // No interaction with the global Context should have happened
        Mockito.verifyNoInteractions(ctx);
    }
}
