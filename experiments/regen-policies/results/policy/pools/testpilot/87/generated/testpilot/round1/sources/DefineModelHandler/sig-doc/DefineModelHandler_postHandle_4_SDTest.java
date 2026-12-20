package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_SDTest {

    /**
     * A simple {@link PropertyDefiner} that always returns the constant value {@code "dummyValue"}.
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
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getPropertyValue() {
            return "dummyValue";
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // a real Context so we can inspect the stored property
        ContextBase context = new ContextBase();

        // mock the ModelInterpretationContext – we only need getContext()
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // build a DefineModel that points to our DummyDefiner
        DefineModel define = new DefineModel();
        define.setName("myTestProperty");
        define.setClassName(DummyDefiner.class.getName());
        // use the SYSTEM scope to also verify that a system property is set
        define.setScope(ActionUtil.Scope.SYSTEM.toString().toLowerCase());

        // the handler under test
        DefineModelHandler handler = new DefineModelHandler();

        // make sure the system property is cleared before the test runs
        System.clearProperty("myTestProperty");

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.postHandle(mic, define);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // the property should be stored in the Logback context
        assertEquals("dummyValue", context.getProperty("myTestProperty"));

        // because we used the SYSTEM scope, the same property must be set as a JVM system property
        assertEquals("dummyValue", System.getProperty("myTestProperty"));

        // clean up the system property to avoid side‑effects for other tests
        System.clearProperty("myTestProperty");
    }
}
