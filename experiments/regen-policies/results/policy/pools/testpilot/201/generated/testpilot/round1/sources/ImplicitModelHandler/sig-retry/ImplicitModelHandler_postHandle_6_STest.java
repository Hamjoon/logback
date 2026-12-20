package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImplicitModelHandler_postHandle_6_STest {

    /**
     * A minimal bean that can be used as a parent component for the
     * {@link ImplicitModelHandler}. It implements {@link LifeCycle} and
     * {@link ContextAware} because Logback expects those interfaces on most
     * components.
     */
    public static class TestBean implements LifeCycle, ContextAware {
        private String name;
        private boolean started = false;
        private Context context;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        // LifeCycle ---------------------------------------------------------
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

        // ContextAware ------------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for test (required by newer ContextAware)
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a parent bean and a mock ModelInterpretationContext
        // -----------------------------------------------------------------
        TestBean parent = new TestBean();

        // mock the Context – the handler only needs it for NoAutoStartUtil
        Context mockContext = Mockito.mock(Context.class);
        parent.setContext(mockContext);

        // mock the BeanDescriptionCache required by the handler and PropertySetter
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // mock the ModelInterpretationContext – only getParentComponent() and
        // getContext() are used by ImplicitModelHandler.postHandle()
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockMic.getParentComponent()).thenReturn(parent);
        Mockito.when(mockMic.getContext()).thenReturn(mockContext);

        // ---------------------------------------------------------------
        // Arrange – create a real ImplicitModel with name/value to set
        // ---------------------------------------------------------------
        ImplicitModel implicitModel = new ImplicitModel();

        // The concrete ImplicitModel class does not expose public setters for
        // the name/value fields, therefore we set them via reflection.
        java.lang.reflect.Field nameField = ImplicitModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(implicitModel, "name"); // property name on the bean

        java.lang.reflect.Field valueField = ImplicitModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(implicitModel, "testValue"); // value to be injected

        // ---------------------------------------------------------------
        // Act – invoke the method under test
        // ---------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, mockCache);
        handler.postHandle(mockMic, implicitModel);

        // ---------------------------------------------------------------
        // Assert – the bean's property must have been set by the handler
        // ---------------------------------------------------------------
        assertEquals("testValue", parent.getName());

        // Additionally verify that the bean was started (NoAutoStartUtil
        // starts LifeCycle components when appropriate).
        assertTrue(parent.isStarted());

        // Verify that the PropertySetter was used – we can do a simple
        // sanity check that the setter did not throw and the bean now holds
        // the expected value.
        PropertySetter setter = new PropertySetter(mockCache, parent);
        assertTrue(setter.isDefined("name"));
    }
}
