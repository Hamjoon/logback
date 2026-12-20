package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit4 test suite for {@link DefineModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal flow – a valid {@link DefineModel} results in a property being set.</li>
 *   <li>Missing property name – handler should abort without touching the context.</li>
 *   <li>Missing class name – handler should abort without touching the context.</li>
 *   <li>Instantiation failure – a non‑PropertyDefiner class leads to {@link ModelHandlerException}.</li>
 *   <li>Stack mismatch – when the object on top of the stack is not the definer, a warning is issued and the property is not set.</li>
 * </ul>
 *
 * No external mocking frameworks are used; all collaborators are real concrete
 * implementations created specifically for the test suite.
 */
public class DefineModelHandlerTest {

    /** Simple in‑memory {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link PropertyDefiner} that also implements {@link LifeCycle}. */
    public static class SimplePropertyDefiner implements PropertyDefiner, LifeCycle {
        private Context context;
        private boolean started = false;
        private final String value;

        public SimplePropertyDefiner() {
            this.value = "simpleValue";
        }

        public SimplePropertyDefiner(String value) {
            this.value = value;
        }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public String getPropertyValue() { return value; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /**
     * Helper subclass exposing setters for the otherwise package‑private fields
     * of {@link DefineModel}.  The real {@code DefineModel} class provides the
     * same setters, but they are not part of the public API we were given.
     */
    private static class TestableDefineModel extends DefineModel {
        public void setName(String name) {
            try {
                java.lang.reflect.Field f = NamedComponentModel.class.getDeclaredField("name");
                f.setAccessible(true);
                f.set(this, name);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        public void setClassName(String className) {
            try {
                java.lang.reflect.Field f = NamedComponentModel.class.getDeclaredField("className");
                f.setAccessible(true);
                f.set(this, className);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        public void setScopeStr(String scopeStr) {
            super.setScopeStr(scopeStr);
        }

        public void setTag(String tag) {
            super.setTag(tag);
        }

        public void setLineNumber(int lineNumber) {
            super.setLineNumber(lineNumber);
        }
    }

    /** Utility to create a fresh handler together with its MIC and context. */
    private static class Fixture {
        final SimpleContext context = new SimpleContext();
        final ModelInterpretationContext mic = new ModelInterpretationContext(context);
        final DefineModelHandler handler = new DefineModelHandler(context);
    }

    @Test
    public void testHandleAndPostHandleSuccessful() throws Exception {
        Fixture f = new Fixture();

        TestableDefineModel model = new TestableDefineModel();
        model.setName("myProp");
        model.setClassName(SimplePropertyDefiner.class.getName());
        model.setScopeStr("local");          // maps to ActionUtil.Scope.LOCAL
        model.setTag("define");
        model.setLineNumber(42);

        // --- handle phase -------------------------------------------------
        f.handler.handle(f.mic, model);
        // after handle the definer must be on the MIC object stack
        assertFalse(f.mic.isObjectStackEmpty());
        assertTrue(f.mic.peekObject() instanceof SimplePropertyDefiner);

        // --- postHandle phase ---------------------------------------------
        f.handler.postHandle(f.mic, model);

        // The object stack must be empty again
        assertTrue(f.mic.isObjectStackEmpty());

        // Property must have been set in the context
        assertEquals("simpleValue", f.context.getProperty("myProp"));
    }

    @Test
    public void testHandleMissingPropertyName() throws Exception {
        Fixture f = new Fixture();

        TestableDefineModel model = new TestableDefineModel();
        model.setName("");                     // missing name
        model.setClassName(SimplePropertyDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(10);

        f.handler.handle(f.mic, model);

        // Because of the error, the handler should not have pushed the definer
        assertTrue(f.mic.isObjectStackEmpty());

        // postHandle must be a no‑op
        f.handler.postHandle(f.mic, model);
        assertNull(f.context.getProperty("")); // no property should exist
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        Fixture f = new Fixture();

        TestableDefineModel model = new TestableDefineModel();
        model.setName("propWithoutClass");
        model.setClassName("");                // missing class name
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(20);

        f.handler.handle(f.mic, model);

        // No object should be on the stack because of the earlier error
        assertTrue(f.mic.isObjectStackEmpty());

        // postHandle must not touch the context
        f.handler.postHandle(f.mic, model);
        assertNull(f.context.getProperty("propWithoutClass"));
    }

    @Test
    public void testHandleInstantiationFailure() {
        Fixture f = new Fixture();

        TestableDefineModel model = new TestableDefineModel();
        model.setName("badProp");
        model.setClassName("java.lang.String"); // String does NOT implement PropertyDefiner
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(30);

        try {
            f.handler.handle(f.mic, model);
            fail("Expected ModelHandlerException due to class cast problem");
        } catch (ModelHandlerException e) {
            // Expected path – the exception should wrap the original cause
            assertNotNull(e.getCause());
        }

        // After the exception the MIC stack must be empty
        assertTrue(f.mic.isObjectStackEmpty());
        // No property must be set
        assertNull(f.context.getProperty("badProp"));
    }

    @Test
    public void testPostHandleStackMismatch() throws Exception {
        Fixture f = new Fixture();

        TestableDefineModel model = new TestableDefineModel();
        model.setName("mismatchProp");
        model.setClassName(SimplePropertyDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(55);

        // Normal handle – pushes the definer
        f.handler.handle(f.mic, model);
        assertFalse(f.mic.isObjectStackEmpty());

        // Push a different object on top to simulate stack corruption
        String bogus = "I am not a definer";
        f.mic.pushObject(bogus);
        assertEquals(bogus, f.mic.peekObject());

        // postHandle should detect the mismatch, issue a warning and leave the stack unchanged
        f.handler.postHandle(f.mic, model);

        // The bogus object must still be on top
        assertEquals(bogus, f.mic.peekObject());

        // Because the definer was not popped, the property must NOT be set
        assertNull(f.context.getProperty("mismatchProp"));
    }

    @Test
    public void testScopeMapping() throws Exception {
        // Verify that the textual scope string is correctly turned into the enum value
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
    }
}
