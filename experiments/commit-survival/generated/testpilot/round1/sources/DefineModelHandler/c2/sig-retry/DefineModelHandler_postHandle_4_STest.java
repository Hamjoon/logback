package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link DefineModelHandler#postHandle(ModelInterpretationContext, DefineModel)}.
 */
public class DefineModelHandler_postHandle_4_STest {

    /**
     * Simple {@link PropertyDefiner} implementation used to verify that the handler
     * correctly instantiates the class, starts it and registers the resulting property
     * value as a substitution property.
     */
    public static class DummyDefiner implements PropertyDefiner {

        private Context context;
        private String name;
        private Scope scope;
        private boolean started = false;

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
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public void setPropertyScope(Scope scope) {
            this.scope = scope;
        }

        @Override
        public Scope getPropertyScope() {
            return this.scope;
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        @Override
        public String getPropertyValue() {
            // The value that the handler is expected to register.
            return "dummyValue";
        }

        // -----------------------------------------------------------------
        // Methods required by ContextAware (super‑interface of PropertyDefiner)
        // -----------------------------------------------------------------
        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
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
        public void addStatus(Status status) {
            // no‑op for test
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock ModelInterpretationContext that returns a
        // real Context instance when getContext() is called.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ContextBase realContext = new ContextBase();
        when(mic.getContext()).thenReturn(realContext);

        // -----------------------------------------------------------------
        // Arrange – build a DefineModel that points to the DummyDefiner.
        // -----------------------------------------------------------------
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");
        defineModel.setClassName(DummyDefiner.class.getName());
        defineModel.setScope(Scope.LOCAL); // matches ActionUtil.Scope.LOCAL

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        DefineModelHandler handler = new DefineModelHandler(realContext);
        handler.postHandle(mic, defineModel);

        // -----------------------------------------------------------------
        // Assert – verify that the handler added the expected substitution
        // property and that the DummyDefiner was started.
        // -----------------------------------------------------------------
        // The handler should have called addSubstitutionProperty on the
        // ModelInterpretationContext with the name and the value returned by
        // DummyDefiner#getPropertyValue().
        verify(mic, times(1)).addSubstitutionProperty("myProp", "dummyValue");

        // Additionally, ensure that the DummyDefiner instance was started.
        // Since the handler creates the instance via reflection we cannot
        // obtain a direct reference, but we can retrieve it from the
        // Context's object map (the handler stores the definer there under
        // the property name).
        Object stored = realContext.getObject("myProp");
        assertNotNull("PropertyDefiner should be stored in the context", stored);
        assertTrue("Stored object must be a PropertyDefiner", stored instanceof PropertyDefiner);
        assertTrue("The PropertyDefiner must have been started",
                ((LifeCycle) stored).isStarted());
    }
}
