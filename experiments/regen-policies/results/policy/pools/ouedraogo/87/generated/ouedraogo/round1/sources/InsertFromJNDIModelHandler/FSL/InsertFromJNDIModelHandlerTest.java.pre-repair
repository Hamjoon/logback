package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.Context as JndiContext;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.Name;
import javax.naming.spi.InitialContextFactory;
import java.util.*;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandlerTest {

    private static final String INITIAL_CONTEXT_FACTORY_PROP = "java.naming.factory.initial";

    private TestContext testContext;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
    }

    @After
    public void tearDown() {
        // restore default JNDI factory (null) to avoid side‑effects on other tests
        System.clearProperty(INITIAL_CONTEXT_FACTORY_PROP);
    }

    /**
     * Helper to create an {@link InsertFromJNDIModel} with the given attributes.
     */
    private InsertFromJNDIModel createModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testMissingAttributesBoth() throws Exception {
        InsertFromJNDIModel model = createModel("", "", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        List<String> messages = testContext.getStatusManager().getMessages();

        assertTrue(messages.stream().anyMatch(m -> m.contains("[" + InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR + "] missing")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("[" + InsertFromJNDIModel.AS_ATTR + "] missing")));
        // No property should have been set
        assertNull(mic.getProperty("anyKey"));
    }

    @Test
    public void testMissingAsAttribute() throws Exception {
        InsertFromJNDIModel model = createModel("java:comp/env/foo", "", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        List<String> messages = testContext.getStatusManager().getMessages();
        assertTrue(messages.stream().anyMatch(m -> m.contains("[" + InsertFromJNDIModel.AS_ATTR + "] missing")));
        // The env‑entry name is present, but because of the missing "as" we never reach JNDI lookup
        assertFalse(messages.stream().anyMatch(m -> m.contains("Failed to lookup JNDI env-entry")));
    }

    @Test
    public void testJndiLookupSuccess() throws Exception {
        // Install a simple JNDI InitialContextFactory that returns a controllable context
        System.setProperty(INITIAL_CONTEXT_FACTORY_PROP,
                SimpleInitialContextFactory.class.getName());

        // Bind a value under the name we will look up
        JndiContext initCtx = new InitialContext();
        initCtx.bind("java:comp/env/myVar", "myValue");

        InsertFromJNDIModel model = createModel("java:comp/env/myVar", "myKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // Verify that the property was set in the MIC
        assertEquals("myValue", mic.getProperty("myKey"));

        // Verify that an informational status was recorded
        List<String> messages = testContext.getStatusManager().getMessages();
        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("Setting variable [myKey] to [myValue] in [LOCAL] scope")));
    }

    @Test
    public void testJndiLookupReturnsEmptyString() throws Exception {
        System.setProperty(INITIAL_CONTEXT_FACTORY_PROP,
                SimpleInitialContextFactory.class.getName());

        JndiContext initCtx = new InitialContext();
        initCtx.bind("java:comp/env/emptyVar", "");

        InsertFromJNDIModel model = createModel("java:comp/env/emptyVar", "emptyKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // Property should NOT be set because the looked‑up value is empty
        assertNull(mic.getProperty("emptyKey"));

        // An error status about null or empty value must be present
        List<String> messages = testContext.getStatusManager().getMessages();
        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("[java:comp/env/emptyVar] has null or empty value")));
    }

    @Test
    public void testJndiLookupThrowsNamingException() throws Exception {
        System.setProperty(INITIAL_CONTEXT_FACTORY_PROP,
                SimpleInitialContextFactory.class.getName());

        // Do NOT bind anything – the lookup will throw a NamingException
        InsertFromJNDIModel model = createModel("java:comp/env/missingVar", "missingKey", "local");
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(testContext);
        handler.handle(mic, model);

        // No property should be set
        assertNull(mic.getProperty("missingKey"));

        // An error status about lookup failure must be present
        List<String> messages = testContext.getStatusManager().getMessages();
        assertTrue(messages.stream()
                .anyMatch(m -> m.contains("Failed to lookup JNDI env-entry [java:comp/env/missingVar]")));
    }

    // -----------------------------------------------------------------------
    // Simple test implementations of Context and StatusManager used by the tests
    // -----------------------------------------------------------------------

    /**
     * Minimal {@link StatusManager} that records the messages of the {@link Status}
     * objects added via {@link ContextAwareBase#addInfo(String)},
     * {@link ContextAwareBase#addWarn(String)} and {@link ContextAwareBase#addError(String)}.
     */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void addInfo(String msg) {
            add(new SimpleStatus(Status.INFO, msg));
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            add(new SimpleStatus(Status.INFO, msg, ex));
        }

        @Override
        public void addWarn(String msg) {
            add(new SimpleStatus(Status.WARN, msg));
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            add(new SimpleStatus(Status.WARN, msg, ex));
        }

        @Override
        public void addError(String msg) {
            add(new SimpleStatus(Status.ERROR, msg));
        }

        @Override
        public void addError(String msg, Throwable ex) {
            add(new SimpleStatus(Status.ERROR, msg, ex));
        }

        // The remaining methods of StatusManager are not required for the tests.
        // They are implemented as no‑ops.

        @Override public void add(Status status, int i) {}
        @Override public int getCount() { return statusList.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public List<Status> getCopyOfStatusList(int i) { return new ArrayList<>(statusList); }
        @Override public void clear() { statusList.clear(); }
        @Override public void addAll(List<Status> list) { statusList.addAll(list); }
        @Override public void addAll(StatusManager sm) { statusList.addAll(sm.getCopyOfStatusList()); }
        @Override public void addAll(StatusManager sm, int i) { statusList.addAll(sm.getCopyOfStatusList(i)); }

        /**
         * Convenience method used by the test cases to obtain just the textual messages.
         */
        List<String> getMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statusList) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }
    }

    /**
     * Very small {@link Status} implementation that stores a level, a message and an optional exception.
     */
    private static class SimpleStatus extends Status {
        private final String message;

        SimpleStatus(int level, String msg) {
            super(level);
            this.message = msg;
        }

        SimpleStatus(int level, String msg, Throwable t) {
            super(level, t);
            this.message = msg;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }

    /**
     * Minimal {@link Context} implementation that supplies the {@link TestStatusManager}
     * and stores properties in a map.
     */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return java.util.concurrent.Executors.newSingleThreadScheduledExecutor(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return java.util.concurrent.Executors.newSingleThreadExecutor(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // -----------------------------------------------------------------------
    // Simple JNDI InitialContextFactory that returns an in‑memory Context
    // -----------------------------------------------------------------------

    public static class SimpleInitialContextFactory implements InitialContextFactory {

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleNamingContext();
        }
    }

    /**
     * Very small {@link javax.naming.Context} implementation backed by a {@link Map}.
     * Only the methods required for the tests are implemented; all others throw
     * {@link UnsupportedOperationException}.
     */
    public static class SimpleNamingContext implements JndiContext {

        private final Map<String, Object> bindings = new HashMap<>();

        @Override public Object lookup(Name name) throws NamingException { return lookup(name.toString()); }

        @Override public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name [" + name + "] not bound");
            }
            return bindings.get(name);
        }

        @Override public void bind(Name name, Object obj) throws NamingException { bind(name.toString(), obj); }

        @Override public void bind(String name, Object obj) throws NamingException {
            if (bindings.containsKey(name)) {
                throw new NamingException("Name [" + name + "] already bound");
            }
            bindings.put(name, obj);
        }

        @Override public void rebind(Name name, Object obj) throws NamingException { rebind(name.toString(), obj); }

        @Override public void rebind(String name, Object obj) throws NamingException {
            bindings.put(name, obj);
        }

        @Override public void unbind(Name name) throws NamingException { unbind(name.toString()); }

        @Override public void unbind(String name) throws NamingException {
            bindings.remove(name);
        }

        @Override public void rename(Name oldName, Name newName) throws NamingException { rename(oldName.toString(), newName.toString()); }

        @Override public void rename(String oldName, String newName) throws NamingException {
            Object obj = bindings.remove(oldName);
            if (obj == null) {
                throw new NamingException("Name [" + oldName + "] not bound");
            }
            bindings.put(newName, obj);
        }

        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public void destroySubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public Context createSubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public Object lookupLink(Name name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public Object lookupLink(String name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public NameParser getNameParser(Name name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public void close() throws NamingException {}

        @Override public String getNameInNamespace() throws NamingException { return ""; }

        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }

        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }

        @Override public Hashtable<?, ?> getEnvironment() throws NamingException { return new Hashtable<>(); }

        @Override public void composeName(Name name, Name prefix) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }

        @Override public Object getObjectInstance(Object obj, Name name, Context nameCtx, Hashtable<?, ?> environment) throws Exception { throw new UnsupportedOperationException(); }
    }
}
