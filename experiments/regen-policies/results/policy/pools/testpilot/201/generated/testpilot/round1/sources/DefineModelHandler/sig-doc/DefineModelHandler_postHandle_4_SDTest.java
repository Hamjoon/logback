package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_postHandle_4_SDTest {

    /**
     * A simple {@link PropertyDefiner} implementation used only for this test.
     * It records whether {@link #start()} has been invoked and returns a constant
     * property value.
     */
    public static class TestDefiner implements PropertyDefiner, LifeCycle {

        private static volatile boolean started = false;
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
        public void setName(String name) {
            // no‑op for the test
        }

        @Override
        public void setPropertyValue(String value) {
            // no‑op for the test
        }

        @Override
        public String getPropertyValue() {
            return "testValue";
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        public static void reset() {
            started = false;
        }

        public static boolean wasStarted() {
            return started;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // Reset static flag in case other tests have run.
        TestDefiner.reset();

        // Mock the Logback Context – we only need to verify that putProperty is called.
        Context mockContext = mock(Context.class);

        // Mock the ModelInterpretationContext to return our mock Context.
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        when(mockInterpretationContext.getContext()).thenReturn(mockContext);

        // Build a DefineModel that references our TestDefiner.
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");
        defineModel.setClass(TestDefiner.class.getName());
        defineModel.setScope(ActionUtil.Scope.CONTEXT.name().toLowerCase()); // "context"
        defineModel.setValue("ignored"); // value is not used by the handler for PropertyDefiner

        // The handler under test.
        DefineModelHandler handler = new DefineModelHandler();

        // Invoke the method under test.
        handler.postHandle(mockInterpretationContext, defineModel);

        // Verify that the PropertyDefiner was started.
        assertTrue("TestDefiner.start() should have been called", TestDefiner.wasStarted());

        // Capture the property that was put into the context.
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockContext, times(1)).putProperty(keyCaptor.capture(), valueCaptor.capture());

        assertEquals("Property name should match the DefineModel name", "myProp", keyCaptor.getValue());
        assertEquals("Property value should be the one returned by TestDefiner", "testValue", valueCaptor.getValue());
    }
}
