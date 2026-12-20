package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.Context as JndiContext;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.*;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandlerTest {

    private static final String INITIAL_CONTEXT_FACTORY_PROP = "java.naming.factory.initial";
    private String originalFactory;

    /** Simple in‑memory JNDI Context used by the tests. */
    private static class SimpleJndiContext implements JndiContext {
        private final Map<String, Object> bindings = new HashMap<>();

        @Override public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name))
                throw new NamingException("Name not bound: " + name);
            return bindings.get(name);
        }

        @Override public void bind(String name, Object obj) throws NamingException {
            bindings.put(name, obj);
        }

        // -----------------------------------------------------------------
        // The remaining JNDI Context methods are not needed for the tests.
        // They are implemented as no‑ops or throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public Object lookup(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.Name composeName(javax.naming.Name name, javax.naming.Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?, ?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException { /* no resources */ }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
    }

    /** Factory that returns the SimpleJndiContext above. */
    public static class TestInitialContextFactory implements InitialContextFactory {
        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return new SimpleJndiContext();
        }
    }

    /** Minimal StatusManager that records messages for assertions. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        // The remaining methods are not needed for the tests and therefore
        // are implemented as no‑ops or simple delegations.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void add(Status status, int i) { add(status); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
    }

    /** Very small concrete Status implementation – enough for the test. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;

        SimpleStatus(String message) { this(message, null); }
        SimpleStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return "test"; }
    }

    /** Very small Context implementation used by the handler. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    private SimpleContext testContext;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() throws Exception {
        // Preserve any existing factory setting and replace it with our test factory.
        originalFactory = System.getProperty(INITIAL_CONTEXT_FACTORY_PROP);
        System.setProperty(INITIAL_CONTEXT_FACTORY_PROP,
                TestInitialContextFactory.class.getName());

        testContext = new SimpleContext();
        mic = new ModelInterpretationContext(testContext);
    }

    @After
    public void tearDown() {
        // Restore the original factory (if any) to avoid side‑effects.
        if (originalFactory != null) {
            System.setProperty(INITIAL_CONTEXT_FACTORY_PROP, originalFactory);
        } else {
            System.clearProperty(INITIAL_CONTEXT_FACTORY_PROP);
        }
    }

    /** Helper to create a model populated with the given attributes. */
    private InsertFromJNDIModel buildModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(testContext, mic);
        assertTrue(handler instanceof InsertFromJNDIModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        assertEquals(InsertFromJNDIModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSuccessSetsProperty() throws Exception {
        // Arrange – bind a value in the fake JNDI context.
        String jndiName = "java:comp/env/myValue";
        String jndiValue = "expectedValue";
        SimpleJndiContext ctx = (SimpleJndiContext) new InitialContext().getEnvironment();
        ctx.bind(jndiName, jndiValue);

        InsertFromJNDIModel model = buildModel(jndiName, "myKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);

        // Act
        handler.handle(mic, model);

        // Assert – the property should be present in the MIC.
        assertEquals(jndiValue, mic.getProperty("myKey"));
    }

    @Test
    public void testHandleMissingEnvEntryNameDoesNotSetProperty() throws Exception {
        InsertFromJNDIModel model = buildModel(null, "myKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);

        handler.handle(mic, model);

        assertNull(mic.getProperty("myKey"));
        // an error status should have been recorded
        assertTrue(((RecordingStatusManager) testContext.getStatusManager())
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR)));
    }

    @Test
    public void testHandleMissingAsAttributeDoesNotSetProperty() throws Exception {
        InsertFromJNDIModel model = buildModel("someJndi", null, "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);

        handler.handle(mic, model);

        assertNull(mic.getProperty(null));
        assertTrue(((RecordingStatusManager) testContext.getStatusManager())
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains(InsertFromJNDIModel.AS_ATTR)));
    }

    @Test
    public void testHandleLookupReturnsEmptyStringLogsError() throws Exception {
        // Bind an empty string in JNDI.
        String jndiName = "java:comp/env/empty";
        SimpleJndiContext ctx = (SimpleJndiContext) new InitialContext().getEnvironment();
        ctx.bind(jndiName, "");

        InsertFromJNDIModel model = buildModel(jndiName, "emptyKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);

        handler.handle(mic, model);

        // Property must not be set.
        assertNull(mic.getProperty("emptyKey"));
        // An error about null/empty value should be present.
        assertTrue(((RecordingStatusManager) testContext.getStatusManager())
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("has null or empty value")));
    }

    @Test
    public void testHandleLookupThrowsNamingExceptionLogsError() throws Exception {
        // Use a name that is *not* bound – the SimpleJndiContext will throw NamingException.
        String missingName = "java:comp/env/doesNotExist";

        InsertFromJNDIModel model = buildModel(missingName, "badKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);

        handler.handle(mic, model);

        // Property must not be set.
        assertNull(mic.getProperty("badKey"));
        // An error about failed lookup should be recorded.
        assertTrue(((RecordingStatusManager) testContext.getStatusManager())
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("Failed to lookup JNDI env-entry")));
    }

    @Test
    public void testHandleWithInvalidScopeUsesDefaultBehaviour() throws Exception {
        // Bind a normal value.
        String jndiName = "java:comp/env/value";
        String jndiValue = "val";
        SimpleJndiContext ctx = (SimpleJndiContext) new InitialContext().getEnvironment();
        ctx.bind(jndiName, jndiValue);

        // Provide an unknown scope string – ActionUtil.stringToScope will return null.
        InsertFromJNDIModel model = buildModel(jndiName, "keyWithBadScope", "unknownScope");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);

        handler.handle(mic, model);

        // Even with a bad scope the property should still be set (the handler does not abort).
        assertEquals(jndiValue, mic.getProperty("keyWithBadScope"));
    }
}
