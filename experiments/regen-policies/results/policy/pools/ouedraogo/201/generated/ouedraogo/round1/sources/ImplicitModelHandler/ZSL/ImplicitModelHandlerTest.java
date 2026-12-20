package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link ImplicitModelHandler}.
 *
 * The tests use real implementations of the Logback classes (no Mockito
 * or other mocking frameworks).  Simple stub implementations of the
 * {@link Context} and {@link StatusManager} interfaces are provided
 * inside the test class.
 */
public class ImplicitModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that records messages passed to
     * {@link ContextAwareBase#addError(String)} and {@link ContextAwareBase#addWarn(String)}.
     */
    private static class DummyContext extends ch.qos.logback.core.spi.ContextAwareBase implements Context {

        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> warnMessages = new ArrayList<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " : " + ex.getMessage());
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<String> getWarnMessages() {
            return warnMessages;
        }

        // -----------------------------------------------------------------
        // Stub implementations of the Context API – only the methods used by
        // the code under test are given a functional body.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple bean used as the parent object for the tests.
     */
    public static class ParentBean {
        private String foo;
        private MyComponent child;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }

        public void setChild(MyComponent child) {
            this.child = child;
        }

        public MyComponent getChild() {
            return child;
        }
    }

    /**
     * Simple component used for complex‑property tests.  It implements
     * {@link LifeCycle} so that we can verify that the handler starts it.
     */
    public static class MyComponent implements LifeCycle {
        private boolean started = false;

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /**
     * Helper to create a fresh {@link ModelInterpretationContext} with a
     * clean object stack and the supplied {@link Context}.
     */
    private ModelInterpretationContext newMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    // -----------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------

    @Test
    public void testHandleWhenObjectStackIsEmpty_setsInErrorFlag() {
        DummyContext ctx = new DummyContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = newMic(ctx); // empty object stack

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        ImplicitModel model = new ImplicitModel();
        model.setTag("anyTag");
        model.addText("anyBody");

        handler.handle(mic, model);

        // The handler should have set its internal error flag and not
        // have thrown any exception.
        assertTrue("handler should be in error state when the object stack is empty",
                handler.inError);
    }

    @Test
    public void testHandleNotFoundAggregation_marksModelSkippedAndLogsWarning() {
        DummyContext ctx = new DummyContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = newMic(ctx);

        // Parent bean does NOT have a property named "unknown"
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        ImplicitModel model = new ImplicitModel();
        model.setTag("unknown"); // property that does not exist

        handler.handle(mic, model);

        // The handler should have recorded an error flag and the model should be skipped.
        assertTrue("handler should be in error state for unknown property", handler.inError);
        assertTrue("model should be marked as skipped", model.isSkipped());

        // The warning message should contain the property name and the parent class name.
        boolean containsTag = ctx.getWarnMessages().stream()
                .anyMatch(msg -> msg.contains("unknown") && msg.contains(ParentBean.class.getName()));
        assertTrue("warning about unknown property should be logged", containsTag);
    }

    @Test
    public void testHandleBasicProperty_setsPropertyOnParentBean() {
        DummyContext ctx = new DummyContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = newMic(ctx);

        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        ImplicitModel model = new ImplicitModel();
        model.setTag("foo");           // matches setFoo(String)
        model.addText("barValue");     // body text

        handler.handle(mic, model);

        // No error flag should be set
        assertFalse("handler should not be in error after handling basic property", handler.inError);
        // The parent bean should have received the value
        assertEquals("barValue", parent.getFoo());
    }

    @Test
    public void testHandleComplexProperty_createsComponentAndAttachesIt() {
        DummyContext ctx = new DummyContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = newMic(ctx);

        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // Prepare the component model
        ImplicitModel componentModel = new ImplicitModel();
        componentModel.setTag("child");            // property name -> setChild(...)
        componentModel.setClassName("myComp");    // short name that will be resolved via import

        // Register the import so that Loader can locate MyComponent
        mic.addImport("myComp", MyComponent.class.getName());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.handle(mic, componentModel);

        // At this point the nested component should have been pushed onto the stack
        assertFalse("object stack should not be empty after doComplex", mic.isObjectStackEmpty());
        Object top = mic.peekObject();
        assertTrue("top of stack should be an instance of MyComponent", top instanceof MyComponent);

        // Now invoke postHandle to finish wiring the component
        handler.postHandle(mic, componentModel);

        // The stack must be back to its original state (only the parent bean)
        assertEquals("object stack should contain only the parent after postHandle",
                1, mic.getObjectStack().size());
        assertSame("parent bean should be back on top of the stack", parent, mic.peekObject());

        // Verify that the child was set on the parent and that its lifecycle was started
        MyComponent child = parent.getChild();
        assertNotNull("parent should have a child component attached", child);
        assertTrue("child component should have been started", child.isStarted());
    }

    @Test
    public void testPostHandleComplexWhenTopOfStackIsWrong_logsError() {
        DummyContext ctx = new DummyContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = newMic(ctx);

        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // Component model as before
        ImplicitModel componentModel = new ImplicitModel();
        componentModel.setTag("child");
        componentModel.setClassName("myComp");
        mic.addImport("myComp", MyComponent.class.getName());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.handle(mic, componentModel);

        // Corrupt the stack: replace the expected component with a different object
        mic.popObject(); // remove the correct component
        mic.pushObject(new Object()); // push a wrong object

        // Invoke postHandle – it should detect the mismatch and log an error
        handler.postHandle(mic, componentModel);

        boolean errorLogged = ctx.getErrorMessages().stream()
                .anyMatch(msg -> msg.contains("The object on the top the of the stack is not the component pushed earlier."));
        assertTrue("handler should log an error when the top of the stack is not the pushed component", errorLogged);
    }
}
