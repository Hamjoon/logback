package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Hashtable;
import javax.naming.*;
import javax.naming.spi.InitialContextFactory;

/**
 * Comprehensive unit tests for {@link InsertFromJNDIModelHandler}.
 *
 * The tests use real implementations (no mocking) for all Logback classes.
 * A tiny in‑memory JNDI implementation is provided via a custom
 * {@link InitialContextFactory}.  The handler is subclassed so that the
 * {@code addInfo}/{@code addError} callbacks can be inspected.
 */
public class InsertFromJNDIModelHandlerTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Context} implementation – only the methods needed by
     * the tests are functional.
     */
    private static class DummyContext implements Context {
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "dummy"; }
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
        // The remaining Context methods are not required for the tests.
        @Override public NamingEnumeration<NameClassPair> list(String name) { return null; }
        @Override public NamingEnumeration<Binding> listBindings(String name) { return null; }
        @Override public void destroySubcontext(String name) throws NamingException {}
        @Override public Context createSubcontext(String name) throws NamingException { return null; }
        @Override public Object lookup(String name) throws NamingException { return null; }
        @Override public Object lookup(Name name) throws NamingException { return null; }
        @Override public void bind(String name, Object obj) throws NamingException {}
        @Override public void bind(Name name, Object obj) throws NamingException {}
        @Override public void rebind(String name, Object obj) throws NamingException {}
        @Override public void rebind(Name name, Object obj) throws NamingException {}
        @Override public void unbind(String name) throws NamingException {}
        @Override public void unbind(Name name) throws NamingException {}
        @Override public void rename(String oldName, String newName) throws NamingException {}
        @Override public void rename(Name oldName, Name newName) throws NamingException {}
        @Override public NamingEnumeration<NameClassPair> listBindings(Name name) throws NamingException { return null; }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }
        @Override public Hashtable<?,?> getEnvironment() throws NamingException { return null; }
        @Override public void close() throws NamingException {}
        @Override public String getNameInNamespace() throws NamingException { return null; }
    }

    /**
     * Subclass of {@link InsertFromJNDIModelHandler} that captures the
     * messages passed to {@code addInfo}/{@code addError}.
     */
    private static class TestableInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableInsertFromJNDIModelHandler(Context context) {
            super(context);
        }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addError(String msg) { errors.add(msg); }
    }

    /**
     * Very small in‑memory JNDI {@link Context}.  It simply returns values
     * from a static map that the test populates.
     */
    private static class SimpleJndiContext implements javax.naming.Context {
        private final Map<String, Object> bindings;

        SimpleJndiContext(Map<String, Object> bindings) {
            this.bindings = new HashMap<>(bindings);
        }

        @Override public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NameNotFoundException("No binding for [" + name + "]");
            }
            return bindings.get(name);
        }

        // The remaining methods are not needed for the tests.
        @Override public Object lookup(Name name) throws NamingException { return lookup(name.toString()); }
        @Override public void bind(String name, Object obj) throws NamingException {}
        @Override public void bind(Name name, Object obj) throws NamingException {}
        @Override public void rebind(String name, Object obj) throws NamingException {}
        @Override public void rebind(Name name, Object obj) throws NamingException {}
        @Override public void unbind(String name) throws NamingException {}
        @Override public void unbind(Name name) throws NamingException {}
        @Override public void rename(String oldName, String newName) throws NamingException {}
        @Override public void rename(Name oldName, Name newName) throws NamingException {}
        @Override public NamingEnumeration<NameClassPair> list(String name) throws NamingException { return null; }
        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { return null; }
        @Override public NamingEnumeration<Binding> listBindings(String name) throws NamingException { return null; }
        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { return null; }
        @Override public void destroySubcontext(String name) throws NamingException {}
        @Override public void destroySubcontext(Name name) throws NamingException {}
        @Override public Context createSubcontext(String name) throws NamingException { return null; }
        @Override public Context createSubcontext(Name name) throws NamingException { return null; }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }
        @Override public Hashtable<?,?> getEnvironment() throws NamingException { return null; }
        @Override public void close() throws NamingException {}
        @Override public String getNameInNamespace() throws NamingException { return ""; }
    }

    /**
     * {@link InitialContextFactory} used by the tests to supply the
     * {@link SimpleJndiContext}.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        @Override public Context getInitialContext(Hashtable<?,?> environment) throws NamingException {
            return new SimpleJndiContext(JndiBindingHolder.bindings);
        }
    }

    /**
     * {@link InitialContextFactory} that always throws a {@link NamingException}
     * – used to test the error handling path.
     */
    public static class ExceptionInitialContextFactory implements InitialContextFactory {
        @Override public Context getInitialContext(Hashtable<?,?> environment) throws NamingException {
            throw new NamingException("Simulated JNDI failure");
        }
    }

    /**
     * Simple holder for the bindings map used by {@link TestInitialContextFactory}.
     */
    private static class JndiBindingHolder {
        static Map<String, Object> bindings = new HashMap<>();
    }

    private static final String ORIGINAL_FACTORY_PROPERTY = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);

    // -------------------------------------------------------------------------
    // Test lifecycle
    // -------------------------------------------------------------------------

    @Before
    public void setUp() {
        // Ensure a clean binding map before each test.
        JndiBindingHolder.bindings.clear();
    }

    @After
    public void tearDown() {
        // Restore the original factory property (if any) to avoid side effects.
        if (ORIGINAL_FACTORY_PROPERTY != null) {
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, ORIGINAL_FACTORY_PROPERTY);
        } else {
            System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
        }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testHandleSuccessfulLookup() throws Exception {
        // Arrange – JNDI binding
        JndiBindingHolder.bindings.put("myEnv", "myValue");
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                TestInitialContextFactory.class.getName());

        // Model
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("myEnv");
        model.setAs("myVar");
        model.setScopeStr("local");

        // Context and MIC
        DummyContext dummyContext = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);

        // Handler
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(dummyContext);

        // Act
        handler.handle(mic, model);

        // Assert – no errors, one info message
        assertTrue("Expected no error messages", handler.errors.isEmpty());
        assertEquals("Expected a single info message", 1, handler.infos.size());
        assertTrue("Info message should contain the variable name and value",
                handler.infos.get(0).contains("Setting variable [myVar] to [myValue]"));

        // The property should be stored in the MIC (via addSubstitutionProperty)
        assertEquals("myValue", mic.getProperty("myVar"));
    }

    @Test
    public void testHandleMissingEnvEntryName() throws Exception {
        // No JNDI setup needed – handler should abort before lookup.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                TestInitialContextFactory.class.getName());

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(null);               // missing
        model.setAs("myVar");
        model.setScopeStr("local");

        DummyContext dummyContext = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(dummyContext);

        handler.handle(mic, model);

        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR + "] missing"));
        assertTrue(handler.infos.isEmpty());

        // No property should have been set
        assertNull(mic.getProperty("myVar"));
    }

    @Test
    public void testHandleMissingAsAttribute() throws Exception {
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                TestInitialContextFactory.class.getName());

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("myEnv");
        model.setAs("");                           // missing / empty
        model.setScopeStr("local");

        DummyContext dummyContext = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(dummyContext);

        handler.handle(mic, model);

        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.AS_ATTR + "] missing"));
        assertTrue(handler.infos.isEmpty());

        // No property should have been set
        assertNull(mic.getProperty(""));
    }

    @Test
    public void testHandleLookupReturnsEmptyString() throws Exception {
        // JNDI binding that returns an empty string
        JndiBindingHolder.bindings.put("myEnv", "");
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                TestInitialContextFactory.class.getName());

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("myEnv");
        model.setAs("myVar");
        model.setScopeStr("local");

        DummyContext dummyContext = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(dummyContext);

        handler.handle(mic, model);

        // Expect an error about null/empty value, no info messages.
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("[myEnv] has null or empty value"));
        assertTrue(handler.infos.isEmpty());

        // Property must not be set.
        assertNull(mic.getProperty("myVar"));
    }

    @Test
    public void testHandleLookupThrowsNamingException() throws Exception {
        // Force JNDIUtil.getInitialContext() to throw a NamingException.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                ExceptionInitialContextFactory.class.getName());

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("anyName");
        model.setAs("myVar");
        model.setScopeStr("local");

        DummyContext dummyContext = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(dummyContext);

        handler.handle(mic, model);

        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("Failed to lookup JNDI env-entry [anyName]"));
        assertTrue(handler.infos.isEmpty());

        // No property should be set.
        assertNull(mic.getProperty("myVar"));
    }
}
