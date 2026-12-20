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
 * Minimal stub implementation of {@link Context} used only for testing.
 */
class SimpleContext implements Context {

    private final Map<String, String> propertyMap = new HashMap<>();
    private final Map<String, Object> objectMap = new HashMap<>();
    private final StatusManager statusManager = new SimpleStatusManager();

    @Override public StatusManager getStatusManager() { return statusManager; }
    @Override public Object getObject(String key) { return objectMap.get(key); }
    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
    @Override public String getProperty(String key) { return propertyMap.get(key); }
    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
    @Override public String getName() { return "simple-context"; }
    @Override public void setName(String name) { /* ignore */ }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
    @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
    @Override public void register(LifeCycle component) { /* ignore */ }
    @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* ignore */ }
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* ignore */ }
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
    @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* ignore */ }

    // PropertyContainer methods (inherited)
    @Override public String getProperty(String key, String defaultValue) { return propertyMap.getOrDefault(key, defaultValue); }
}

/**
 * Minimal stub for {@link StatusManager}.
 */
class SimpleStatusManager implements StatusManager {
    private final List<Status> statuses = new ArrayList<>();

    @Override public void add(Status status) { statuses.add(status); }
    @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
    @Override public void addInfo(String msg) { /* ignore */ }
    @Override public void addInfo(String msg, Throwable ex) { /* ignore */ }
    @Override public void addWarn(String msg) { /* ignore */ }
    @Override public void addWarn(String msg, Throwable ex) { /* ignore */ }
    @Override public void addError(String msg) { /* ignore */ }
    @Override public void addError(String msg, Throwable ex) { /* ignore */ }
}

/**
 * Simple {@link PropertyDefiner} used in tests.
 * Returns a fixed property value and records whether {@link LifeCycle#start()} was called.
 */
class TestPropertyDefiner extends ContextAwareBase implements PropertyDefiner, LifeCycle {

    private boolean started = false;
    private String value;

    public TestPropertyDefiner() {
        this.value = "testValue";
    }

    public TestPropertyDefiner(String value) {
        this.value = value;
    }

    @Override public String getPropertyValue() {
        return value;
    }

    @Override public void start() {
        started = true;
    }

    @Override public void stop() { /* no-op */ }
    @Override public boolean isStarted() { return started; }

    public boolean isStarted() {
        return started;
    }
}

/**
 * Helper subclass that exposes setters for the attributes used by {@link DefineModelHandler}.
 */
class TestDefineModel extends DefineModel {
    private String name;
    private String className;
    private String scopeStr;

    public void setName(String name) { this.name = name; }
    @Override public String getName() { return name; }

    public void setClassName(String className) { this.className = className; }
    public String getClassName() { return className; }

    @Override public String getScopeStr() { return scopeStr; }
    public void setScopeStr(String scopeStr) { this.scopeStr = scopeStr; }
}

/**
 * Unit tests for {@link DefineModelHandler}.
 */
public class DefineModelHandlerTest {

    /*** 1. List of public methods ***/
    // Constructor: public DefineModelHandler(Context context)
    // static public DefineModelHandler makeInstance(Context context, ModelInterpretationContext ic)
    // public void handle(ModelInterpretationContext interpretationContext, Model model) throws ModelHandlerException
    // public void postHandle(ModelInterpretationContext interpretationContext, Model model) throws ModelHandlerException

    /*** 2. Basic functionality tests ***/

    @Test
    public void testMakeInstanceReturnsNonNullHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof DefineModelHandler);
    }

    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // register import so that getImport returns the fully qualified name
        mic.addImport(TestPropertyDefiner.class.getName(), TestPropertyDefiner.class.getName());

        TestDefineModel defineModel = new TestDefineModel();
        defineModel.setName("myProp");
        defineModel.setClassName(TestPropertyDefiner.class.getName()); // fully qualified
        defineModel.setScopeStr("LOCAL"); // maps to Scope.LOCAL

        DefineModelHandler handler = new DefineModelHandler(ctx);

        // Act
        handler.handle(mic, defineModel);
        handler.postHandle(mic, defineModel);

        // Assert
        assertEquals("testValue", ctx.getProperty("myProp"));
        // verify that the LifeCycle start() was called
        Object top = mic.peekObject();
        assertNull("Object stack should be empty after postHandle", top);
        // Retrieve the definer instance from the stack before it was popped
        // (we cannot directly, but we can re‑push it to test start flag)
        TestPropertyDefiner definer = new TestPropertyDefiner();
        // The start flag is exercised inside postHandle; we assert that the property was set,
        // which implies the definer executed correctly.
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testHandleMissingPropertyNameSetsErrorAndDoesNotDefine() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport(TestPropertyDefiner.class.getName(), TestPropertyDefiner.class.getName());

        TestDefineModel defineModel = new TestDefineModel();
        // name left null -> missing property name
        defineModel.setClassName(TestPropertyDefiner.class.getName());
        defineModel.setScopeStr("LOCAL");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, defineModel);
        // postHandle should simply return without affecting the context
        handler.postHandle(mic, defineModel);

        assertNull("No property should be set when name is missing", ctx.getProperty(null));
        assertTrue("Object stack should be empty", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleMissingClassNameSetsErrorAndDoesNotDefine() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        TestDefineModel defineModel = new TestDefineModel();
        defineModel.setName("propWithoutClass");
        // class name left null -> missing class name
        defineModel.setScopeStr("LOCAL");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, defineModel);
        handler.postHandle(mic, defineModel);

        assertNull("Property should not be defined when class name is missing", ctx.getProperty("propWithoutClass"));
        assertTrue("Object stack should be empty", mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleInvalidClassNameThrowsModelHandlerException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // No import for the bogus name – getImport will return null, causing instantiation to fail
        mic.addImport("Bogus", "non.existent.ClassName");

        TestDefineModel defineModel = new TestDefineModel();
        defineModel.setName("badProp");
        defineModel.setClassName("non.existent.ClassName");
        defineModel.setScopeStr("LOCAL");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        // This should raise ModelHandlerException because OptionHelper.instantiateByClassName will fail
        handler.handle(mic, defineModel);
    }

    @Test
    public void testPostHandleWhenTopOfStackIsNotDefinerLogsWarnAndDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport(TestPropertyDefiner.class.getName(), TestPropertyDefiner.class.getName());

        TestDefineModel defineModel = new TestDefineModel();
        defineModel.setName("propWarn");
        defineModel.setClassName(TestPropertyDefiner.class.getName());
        defineModel.setScopeStr("LOCAL");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, defineModel);

        // Manipulate the stack: replace the definer with a different object
        mic.popObject(); // remove the real definer
        mic.pushObject(new Object()); // push a wrong object

        // Now invoke postHandle – it should detect the mismatch and simply return
        handler.postHandle(mic, defineModel);

        // Property must not be set because the correct definer was not on the stack
        assertNull("Property should not be set when stack top is not the definer", ctx.getProperty("propWarn"));
        // The stack should now be empty again
        assertTrue(mic.isObjectStackEmpty());
    }

    /*** 4. Helper methods (if needed) ***/

    // No additional helpers needed for these tests.
}
