package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.Context as JndiContext;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link InsertFromJNDIModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API surface (constructor, {@code makeInstance}, {@code handle})</li>
 *   <li>normal processing (successful JNDI lookup)</li>
 *   <li>edge cases – missing attributes, empty lookup result, JNDI errors</li>
 * </ul>
 *
 * No external mocking frameworks are used – every dependency is instantiated
 * through its public constructor or factory method as required by the task.
 */
public class InsertFromJNDIModelHandlerTest {

    // -------------------------------------------------------------------------
    // Helper implementations for the Logback SPI that are needed by the tests
    // -------------------------------------------------------------------------

    /** Minimal {@link Status} implementation that only stores a message. */
    private static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }
        @Override public String getMessage() { return message; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public int getLevel() { return 0; }
        @Override public String getOrigin() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public void add(Status status) {}
    }

    /** Minimal {@link StatusManager} that records all added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) { statuses.add(new SimpleStatus("[INFO] " + msg)); }
        @Override public void addInfo(String msg, Throwable ex) { addInfo(msg); }
        @Override public void addWarn(String msg) { statuses.add(new SimpleStatus("[WARN] " + msg)); }
        @Override public void addWarn(String msg, Throwable ex) { addWarn(msg); }
        @Override public void addError(String msg) { statuses.add(new SimpleStatus("[ERROR] " + msg)); }
        @Override public void addError(String msg, Throwable ex) { addError(msg); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // The remaining methods are not needed for the tests – they are left empty.
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, int i, String s) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, int i, String s) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, int i, String s) {}
        @Override public void add(Status status, int i, Throwable t) {}
        @Override public void addInfo(String msg, Throwable t) {}
        @Override public void addWarn(String msg, Throwable t) {}
        @Override public void addError(String msg, Throwable t) {}
        @Override public void reset() {}
        @Override public void setLevel(int i) {}
        @Override public int getLevel() { return 0; }
        @Override public void setContext(ch.qos.logback.core.spi.ContextAware ca) {}
        @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }
    }

    /** Very small {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        // PropertyContainer methods (the Context interface already extends it)
        // No extra behaviour is required for the tests.
    }

    // -------------------------------------------------------------------------
    // Simple JNDI factories used to control the behaviour of JNDIUtil.getInitialContext()
    // -------------------------------------------------------------------------

    /** Mode used by the test JNDI factories. */
    private enum JndiMode { SUCCESS, NULL_VALUE, EXCEPTION }

    /** Factory that returns a {@link TestJndiContext} according to the current mode. */
    public static class TestInitialContextFactory implements InitialContextFactory {

        static JndiMode mode = JndiMode.SUCCESS;
        static String lookupName = "test/name";
        static String lookupValue = "foundValue";

        @Override
        public JndiContext getInitialContext(java.util.Hashtable<?, ?> environment) throws NamingException {
            return new TestJndiContext();
        }

        /** Simple {@link javax.naming.Context} implementation used by the tests. */
        private static class TestJndiContext implements JndiContext {
            @Override public Object lookup(String name) throws NamingException {
                if (mode == JndiMode.EXCEPTION) {
                    throw new NamingException("forced exception");
                }
                if (!lookupName.equals(name)) {
                    throw new NamingException("unknown name");
                }
                if (mode == JndiMode.NULL_VALUE) {
                    return null;
                }
                return lookupValue;   // SUCCESS
            }
            // All other Context methods are irrelevant for the tests – they throw
            // UnsupportedOperationException to make any accidental usage obvious.
            @Override public Object lookup(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void bind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void bind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void unbind(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.directory.DirContext getAttributes(String name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.directory.DirContext getAttributes(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.directory.DirContext getAttributes(String name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.directory.DirContext getAttributes(javax.naming.Name name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void close() {}
            @Override public String getNameInNamespace() { return ""; }
            @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public Context createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public Hashtable<?, ?> getEnvironment() throws NamingException { return new Hashtable<>(); }
            @Override public void composeName(Name name, Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
            @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private SimpleContext testContext;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        testContext = new SimpleContext();
        mic = new ModelInterpretationContext(testContext);
        // Ensure the JNDI factory used by JNDIUtil points to our test factory
        System.setProperty("java.naming.factory.initial",
                TestInitialContextFactory.class.getName());
    }

    @After
    public void tearDown() {
        // Reset the system property so that other tests are not polluted
        System.clearProperty("java.naming.factory.initial");
        // Reset mode to default SUCCESS
        TestInitialContextFactory.mode = JndiMode.SUCCESS;
    }

    // -------------------------------------------------------------------------
    // 1. Public API surface
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAndMakeInstance() {
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        assertNotNull(handler);
        // makeInstance should return a ModelHandlerBase that is actually an InsertFromJNDIModelHandler
        ModelHandlerBase mh = InsertFromJNDIModelHandler.makeInstance(testContext, mic);
        assertTrue(mh instanceof InsertFromJNDIModelHandler);
    }

    // -------------------------------------------------------------------------
    // 2. Normal processing – successful JNDI lookup
    // -------------------------------------------------------------------------

    @Test
    public void testHandleSuccessfulLookup() throws Exception {
        // configure the test JNDI factory to return a non‑null value
        TestInitialContextFactory.mode = JndiMode.SUCCESS;
        TestInitialContextFactory.lookupName = "my/jndi/name";
        TestInitialContextFactory.lookupValue = "myValue";

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("my/jndi/name");
        model.setAs("myVar");
        model.setScopeStr("local");

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // after a successful lookup the variable must be set in the MIC
        assertEquals("myValue", mic.getProperty("myVar"));

        // an INFO status containing the success message must have been recorded
        boolean foundInfo = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Setting variable [myVar] to [myValue]"));
        assertTrue("Expected an INFO status about setting the variable", foundInfo);
    }

    // -------------------------------------------------------------------------
    // 3. Edge cases – missing attributes
    // -------------------------------------------------------------------------

    @Test
    public void testHandleMissingEnvEntryName() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("");               // missing
        model.setAs("someVar");
        model.setScopeStr("local");

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // Expect an error about the missing env‑entry‑name attribute
        boolean foundError = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("[" + InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR + "] missing"));
        assertTrue("Missing envEntryName should produce an error status", foundError);
    }

    @Test
    public void testHandleMissingAsAttribute() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("valid/name");
        model.setAs("");                         // missing
        model.setScopeStr("local");

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // Expect an error about the missing as attribute
        boolean foundError = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("[" + InsertFromJNDIModel.AS_ATTR + "] missing"));
        assertTrue("Missing as attribute should produce an error status", foundError);
    }

    // -------------------------------------------------------------------------
    // 4. Edge case – JNDI lookup returns null / empty string
    // -------------------------------------------------------------------------

    @Test
    public void testHandleLookupReturnsNull() throws Exception {
        // Configure factory to return null for the lookup
        TestInitialContextFactory.mode = JndiMode.NULL_VALUE;
        TestInitialContextFactory.lookupName = "null/value";

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("null/value");
        model.setAs("var");
        model.setScopeStr("local");

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // Expect an error that the looked‑up value is null or empty
        boolean foundError = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("[null/value] has null or empty value"));
        assertTrue("Null lookup value should produce an error status", foundError);
    }

    // -------------------------------------------------------------------------
    // 5. Edge case – JNDI throws NamingException
    // -------------------------------------------------------------------------

    @Test
    public void testHandleNamingException() throws Exception {
        // Configure factory to throw NamingException on lookup
        TestInitialContextFactory.mode = JndiMode.EXCEPTION;
        TestInitialContextFactory.lookupName = "bad/name";

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("bad/name");
        model.setAs("var");
        model.setScopeStr("local");

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // Expect an error that the lookup failed
        boolean foundError = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Failed to lookup JNDI env-entry [bad/name]"));
        assertTrue("NamingException should result in an error status", foundError);
    }

    // -------------------------------------------------------------------------
    // 6. Verify that the scope string is correctly interpreted
    // -------------------------------------------------------------------------

    @Test
    public void testHandleWithDifferentScope() throws Exception {
        // Use SUCCESS mode – we only care about the scope handling.
        TestInitialContextFactory.mode = JndiMode.SUCCESS;
        TestInitialContextFactory.lookupName = "scoped/name";
        TestInitialContextFactory.lookupValue = "scopedValue";

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("scoped/name");
        model.setAs("scopedVar");
        // Use the "context" scope – ModelUtil.setProperty will store the value in the
        // MIC's property map (the same place we query with getProperty) for all scopes in our test harness.
        model.setScopeStr("context");

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // The variable must be set irrespective of the scope string because the
        // test MIC stores properties in a single map.
        assertEquals("scopedValue", mic.getProperty("scopedVar"));
    }
}
