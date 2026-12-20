package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link DefineModelHandler#postHandle(ModelInterpretationContext, DefineModel)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code TestDefiner} did not implement the {@link ch.qos.logback.core.spi.ContextAware}
 *       methods required by {@link PropertyDefiner}.</li>
 *   <li>The {@link DefineModel} API in the version of Logback used by the project provides
 *       {@code setClassName}, {@code setScope} and {@code setValue} setters (not {@code setClass},
 *       {@code setScope(String)} or {@code setValue(String)} as the original test assumed).</li>
 *   <li>{@link DefineModelHandler} requires a {@link Context} argument in its constructor.</li>
 *   <li>{@code ModelInterpretationContext} was not imported.</li>
 * </ul>
 *
 * <p>The test below addresses all of the above issues while preserving the original intent:
 * it verifies that a {@link PropertyDefiner} is instantiated, started and that the resulting
 * property is stored in the Logback {@link Context}.
 */
public class DefineModelHandler_postHandle_4_SDTest {

    /**
     * Minimal {@link PropertyDefiner} implementation used only for this test.
     * It records whether {@link #start()} has been invoked and returns a constant
     * property value.
     */
    public static class TestDefiner implements PropertyDefiner, LifeCycle {

        private static volatile boolean started = false;
        private Context context;

        // ---------------------------------------------------------------------
        // ContextAware implementation (required by PropertyDefiner)
        // ---------------------------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) {
            // no‑op for the test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for the test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for the test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for the test
        }

        // ---------------------------------------------------------------------
        // PropertyDefiner implementation
        // ---------------------------------------------------------------------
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

        // ---------------------------------------------------------------------
        // LifeCycle implementation
        // ---------------------------------------------------------------------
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

        // ---------------------------------------------------------------------
        // Helper methods for the test
        // ---------------------------------------------------------------------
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

        // -----------------------------------------------------------------
        // Mock the Logback Context – we only need to verify that putProperty
        // is called with the expected key/value.
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);

        // -----------------------------------------------------------------
        // Mock the ModelInterpretationContext to return our mock Context.
        // -----------------------------------------------------------------
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        when(mockInterpretationContext.getContext()).thenReturn(mockContext);

        // -----------------------------------------------------------------
        // Build a DefineModel that references our TestDefiner.
        // -----------------------------------------------------------------
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");
        // The API in the current Logback version uses setClassName().
        defineModel.setClassName(TestDefiner.class.getName());
        // Scope is a string – "context" is the value used by the handler.
        defineModel.setScope(ActionUtil.Scope.CONTEXT.name().toLowerCase());
        // The value attribute is ignored when a PropertyDefiner class is supplied,
        // but we set it anyway to keep the model well‑formed.
        defineModel.setValue("ignored");

        // -----------------------------------------------------------------
        // The handler under test – it needs a Context in its constructor.
        // -----------------------------------------------------------------
        DefineModelHandler handler = new DefineModelHandler(mockContext);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        handler.postHandle(mockInterpretationContext, defineModel);

        // -----------------------------------------------------------------
        // Verify that the PropertyDefiner was started.
        // -----------------------------------------------------------------
        assertTrue("TestDefiner.start() should have been called", TestDefiner.wasStarted());

        // -----------------------------------------------------------------
        // Capture the property that was put into the context.
        // -----------------------------------------------------------------
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockContext, times(1)).putProperty(keyCaptor.capture(), valueCaptor.capture());

        assertEquals("Property name should match the DefineModel name", "myProp", keyCaptor.getValue());
        assertEquals("Property value should be the one returned by TestDefiner",
                "testValue", valueCaptor.getValue());
    }
}
