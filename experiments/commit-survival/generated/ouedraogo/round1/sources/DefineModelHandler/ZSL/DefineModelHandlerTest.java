package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Stack;

/**
 * JUnit‑4 test suite for {@link DefineModelHandler}.
 * <p>
 * The tests use only the public API shown in the problem statement and
 * concrete helper classes that are defined inside the test file.  No
 * mocking of library classes is performed – real objects are created
 * through their constructors.
 */
public class DefineModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that stores properties
     * and generic objects in maps.  All other operations are no‑ops
     * because they are not needed by the code under test.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple {@link PropertyDefiner} that also implements {@link LifeCycle}.
     * The property value can be configured via a setter; the {@code start}
     * method just flips a flag that the test can inspect if needed.
     */
    public static class TestPropertyDefiner extends ContextAwareBase implements PropertyDefiner, LifeCycle {
        private String propertyValue = "defaultValue";
        private boolean started = false;

        public void setPropertyValue(String value) {
            this.propertyValue = value;
        }

        @Override
        public String getPropertyValue() {
            return propertyValue;
        }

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
    }

    /**
     * Concrete subclass of {@link DefineModel} exposing the setters that are
     * required for the tests.  The real Logback model classes provide these
     * setters, but they are omitted from the API excerpt, therefore we
     * create a thin wrapper.
     */
    private static class TestDefineModel extends DefineModel {
        private String name;
        private String className;
        private String scopeStr;
        private String tag = "define";
        private int lineNumber = 0;

        public void setName(String name) { this.name = name; }
        @Override public String getName() { return name; }

        public void setClassName(String className) { this.className = className; }
        public String getClassName() { return className; }

        @Override public String getScopeStr() { return scopeStr; }
        public void setScopeStr(String scopeStr) { this.scopeStr = scopeStr; }

        @Override public String getTag() { return tag; }
        public void setTag(String tag) { this.tag = tag; }

        @Override public int getLineNumber() { return lineNumber; }
        public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} backed by a
     * {@link SimpleContext}.
     */
    private ModelInterpretationContext createInterpretationContext() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /**
     * -----------------------------------------------------------------
     * 1. Normal flow – a valid DefineModel results in a property being
     *    added to the context.
     * -----------------------------------------------------------------
     */
    @Test
    public void testHandleAndPostHandle_successful() throws Exception {
        // Arrange -------------------------------------------------------
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // make the class name importable via the MIC import map
        mic.addImport("myDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("myProp");
        model.setClassName("myDefiner"); // the key that will be resolved by the import map
        model.setScopeStr("LOCAL");
        model.setTag("define");
        model.setLineNumber(42);

        DefineModelHandler handler = new DefineModelHandler(ctx);

        // Act -----------------------------------------------------------
        handler.handle(mic, model);
        // the definer should now be on top of the MIC object stack
        Object top = mic.peekObject();
        assertTrue("Definer must be pushed on the stack", top instanceof TestPropertyDefiner);
        TestPropertyDefiner definer = (TestPropertyDefiner) top;
        // customise the value returned by the definer
        definer.setPropertyValue("generatedValue");

        handler.postHandle(mic, model);

        // Assert --------------------------------------------------------
        // The property must be stored in the context (LOCAL scope ends up in
        // the context's property map – ActionUtil.setProperty respects the scope,
        // but for the unit test we only need to see the value appear).
        assertEquals("generatedValue", ctx.getProperty("myProp"));
        // LifeCycle.start() should have been called
        assertTrue("LifeCycle.start() must have been invoked", definer.isStarted());
    }

    /**
     * -----------------------------------------------------------------
     * 2. Missing property name – the handler should record an error and
     *    abort further processing.
     * -----------------------------------------------------------------
     */
    @Test
    public void testHandle_missingPropertyName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("myDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName(null);                     // missing name
        model.setClassName("myDefiner");
        model.setScopeStr("LOCAL");
        model.setTag("define");
        model.setLineNumber(15);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // Because of the error the definer must NOT be on the stack
        assertTrue("Object stack must be empty after error", mic.isObjectStackEmpty());

        // postHandle must simply return without touching the context
        handler.postHandle(mic, model);
        assertTrue("No property should have been added to the context",
                ctx.getCopyOfPropertyMap().isEmpty());
    }

    /**
     * -----------------------------------------------------------------
     * 3. Missing class name – the handler should record an error and
     *    skip the rest of the processing.
     * -----------------------------------------------------------------
     */
    @Test
    public void testHandle_missingClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // No import needed because className is missing

        TestDefineModel model = new TestDefineModel();
        model.setName("propWithoutClass");
        model.setClassName(null);                // missing class name
        model.setScopeStr("LOCAL");
        model.setTag("define");
        model.setLineNumber(20);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // No definer is pushed onto the stack
        assertTrue("Object stack must be empty after missing class name", mic.isObjectStackEmpty());

        // postHandle must be a no‑op
        handler.postHandle(mic, model);
        assertTrue("Context must stay untouched", ctx.getCopyOfPropertyMap().isEmpty());
    }

    /**
     * -----------------------------------------------------------------
     * 4. Instantiation failure – an unknown class name should cause a
     *    {@link ModelHandlerException} to be thrown.
     * -----------------------------------------------------------------
     */
    @Test(expected = ModelHandlerException.class)
    public void testHandle_instantiationFailure() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Import a non‑existent class name (the import map will resolve to the same string)
        mic.addImport("badDefiner", "non.existent.FakeDefiner");

        TestDefineModel model = new TestDefineModel();
        model.setName("badProp");
        model.setClassName("badDefiner");        // will resolve to a class that cannot be loaded
        model.setScopeStr("LOCAL");
        model.setTag("define");
        model.setLineNumber(30);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        // This call must throw ModelHandlerException
        handler.handle(mic, model);
    }

    /**
     * -----------------------------------------------------------------
     * 5. Verify that {@code makeInstance} simply creates a new handler.
     * -----------------------------------------------------------------
     */
    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler h = DefineModelHandler.makeInstance(ctx, new ModelInterpretationContext(ctx));
        assertNotNull("makeInstance must return a non‑null handler", h);
        assertEquals("Handler should retain the supplied context", ctx, h.getContext());
    }

    /**
     * -----------------------------------------------------------------
     * 6. The protected method {@code getSupportedModelClass} must return
     *    {@link DefineModel}.  We verify it via reflection because it is
     *    not part of the public API.
     * -----------------------------------------------------------------
     */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        java.lang.reflect.Method m = DefineModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<DefineModel> clazz = (Class<DefineModel>) m.invoke(handler);
        assertEquals("Supported model class must be DefineModel", DefineModel.class, clazz);
    }
}
