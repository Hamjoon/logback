package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import javax.naming.Context as JndiContext;
import javax.naming.InitialContext;
import javax.naming.InitialContextFactory;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactoryBuilder;
import javax.naming.spi.NamingManager;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Tests for {@link InsertFromJNDIModelHandler}.
 *
 * The tests create a minimal {@link Context} implementation, a simple
 * {@link StatusManager} implementation, and a custom JNDI {@link InitialContextFactory}
 * that returns a stub {@link javax.naming.Context}.  No external libraries are used
 * and no mocking frameworks are required.
 */
public class InsertFromJNDIModelHandlerTest {

    /** Simple in‑memory StatusManager that records messages. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The remaining methods of StatusManager are not needed for the tests.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, int i1) { add(status); }
        @Override public void add(Status status, int i, int i1, int i2) { add(status); }
        @Override public void add(Status status, int i, int i1, int i2, int i3) { add(status); }
        @Override public void add(Status status, int i, int i1, int i2, int i3, int i4) { add(status); }
        @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5) { add(status); }
    }

    /** Minimal {@link Status} implementation. */
    static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
    }

    /** Very small {@link Context} implementation that stores properties in a map. */
    static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Stub JNDI {@link javax.naming.Context} that returns values from a map. */
    static class SimpleJndiContext implements JndiContext {
        private final Map<String, Object> bindings = new HashMap<>();

        SimpleJndiContext(Map<String, Object> bindings) {
            this.bindings.putAll(bindings);
        }

        @Override public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not bound: " + name);
            }
            return bindings.get(name);
        }

        // The remaining methods are not required for the tests.
        @Override public Object lookup(javax.naming.Name name) throws NamingException { return lookup(name.toString()); }
        @Override public void bind(String name, Object obj) throws NamingException {}
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException {}
        @Override public void rebind(String name, Object obj) throws NamingException {}
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException {}
        @Override public void unbind(String name) throws NamingException {}
        @Override public void unbind(javax.naming.Name name) throws NamingException {}
        @Override public void rename(String oldName, String newName) throws NamingException {}
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException {}
        @Override public javax.naming.directory.DirContext getDefaultInstance() { return null; }
        @Override public java.util.Hashtable<?,?> getEnvironment() { return null; }
        @Override public void close() {}
        @Override public String getNameInNamespace() { return ""; }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) throws NamingException { return null; }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) throws NamingException { return null; }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) throws NamingException { return null; }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) throws NamingException { return null; }
        @Override public void destroySubcontext(String name) throws NamingException {}
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException {}
        @Override public javax.naming.Context createSubcontext(String name) throws NamingException { return null; }
        @Override public javax.naming.Context createSubcontext(javax.naming.Name name) throws NamingException { return null; }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }
        @Override public java.util.Hashtable<?,?> getEnvironment() { return null; }
        @Override public javax.naming.NameParser getNameParser(String name) throws NamingException { return null; }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) throws NamingException { return null; }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(javax.naming.Name name) throws NamingException { return null; }
        @Override public javax.naming.NamingEnumeration<javax.naming.Binding> listBindings(javax.naming.Name name) throws NamingException { return null; }
        @Override public Object lookupLink(String name) throws NamingException { return null; }
        @Override public Object lookupLink(javax.naming.Name name) throws NamingException { return null; }
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException {}
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException {}
        @Override public void unbind(javax.naming.Name name) throws NamingException {}
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException {}
        @Override public javax.naming.Context createSubcontext(javax.naming.Name name) throws NamingException { return null; }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }
        @Override public java.util.Hashtable<?,?> getEnvironment() { return null; }
        @Override public String getNameInNamespace() { return null; }
    }

    /** {@link InitialContextFactory} that returns a {@link SimpleJndiContext}. */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        private final Map<String, Object> bindings;
        private final NamingException exceptionToThrow;

        SimpleInitialContextFactory(Map<String, Object> bindings) {
            this.bindings = bindings;
            this.exceptionToThrow = null;
        }

        SimpleInitialContextFactory(NamingException exceptionToThrow) {
            this.bindings = Collections.emptyMap();
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return new SimpleJndiContext(bindings);
        }
    }

    /** Helper to install a custom JNDI factory for the duration of a test. */
    static class JndiHelper implements AutoCloseable {
        private final String previousFactory;
        private final String previousUrlPkgPrefixes;

        JndiHelper(InitialContextFactory factory) {
            // remember previous values
            previousFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
            previousUrlPkgPrefixes = System.getProperty(Context.URL_PKG_PREFIXES);

            // install our factory
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, factory.getClass().getName());
            // make sure the factory class is visible to the JNDI loader
            System.setProperty(Context.URL_PKG_PREFIXES, factory.getClass().getPackage().getName());
        }

        @Override
        public void close() {
            // restore previous values
            if (previousFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, previousFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
            if (previousUrlPkgPrefixes != null) {
                System.setProperty(Context.URL_PKG_PREFIXES, previousUrlPkgPrefixes);
            } else {
                System.clearProperty(Context.URL_PKG_PREFIXES);
            }
        }
    }

    /** Subclass that records info / error messages in lists instead of using a StatusManager. */
    static class RecordingInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        RecordingInsertFromJNDIModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }
    }

    /** Utility to create a model with the given attributes. */
    private InsertFromJNDIModel createModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testMissingEnvEntryName() {
        SimpleContext ctx = new SimpleContext();
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        InsertFromJNDIModel model = createModel(null, "myVar", "local");

        handler.detachedHandle(mic, model);

        assertTrue("Expected an error about missing envEntryName", handler.errors.stream()
                .anyMatch(s -> s.contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR)));
        assertTrue("No info messages should be produced", handler.infos.isEmpty());
    }

    @Test
    public void testMissingAsAttribute() {
        SimpleContext ctx = new SimpleContext();
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        InsertFromJNDIModel model = createModel("java:comp/env/foo", null, "local");

        handler.detachedHandle(mic, model);

        assertTrue("Expected an error about missing AS attribute", handler.errors.stream()
                .anyMatch(s -> s.contains(InsertFromJNDIModel.AS_ATTR)));
        assertTrue("No info messages should be produced", handler.infos.isEmpty());
    }

    @Test
    public void testBothAttributesMissing() {
        SimpleContext ctx = new SimpleContext();
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        InsertFromJNDIModel model = createModel("", "", "local");

        handler.detachedHandle(mic, model);

        assertEquals("Two errors expected (envEntryName and as)", 2, handler.errors.size());
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR)));
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains(InsertFromJNDIModel.AS_ATTR)));
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testSuccessfulLookupAndPropertySet() throws Exception {
        // Prepare JNDI bindings
        Map<String, Object> bindings = new HashMap<>();
        bindings.put("java:comp/env/foo", "barValue");
        SimpleInitialContextFactory factory = new SimpleInitialContextFactory(bindings);

        try (JndiHelper ignored = new JndiHelper(factory)) {
            SimpleContext ctx = new SimpleContext();
            RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);
            ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
            InsertFromJNDIModel model = createModel("java:comp/env/foo", "myVar", "local");

            handler.detachedHandle(mic, model);

            // Verify info message
            assertTrue("Info about setting variable should be present",
                    handler.infos.stream().anyMatch(s -> s.contains("Setting variable [myVar]")));

            // Verify that the property was set in the MIC (LOCAL scope)
            assertEquals("barValue", mic.getProperty("myVar"));
            assertTrue("No error messages expected", handler.errors.isEmpty());
        }
    }

    @Test
    public void testLookupReturnsNullOrEmpty() throws Exception {
        Map<String, Object> bindings = new HashMap<>();
        bindings.put("java:comp/env/empty", null);
        SimpleInitialContextFactory factory = new SimpleInitialContextFactory(bindings);

        try (JndiHelper ignored = new JndiHelper(factory)) {
            SimpleContext ctx = new SimpleContext();
            RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);
            ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
            InsertFromJNDIModel model = createModel("java:comp/env/empty", "myVar", "local");

            handler.detachedHandle(mic, model);

            assertTrue("Expected an error about null or empty value",
                    handler.errors.stream().anyMatch(s -> s.contains("has null or empty value")));
            assertTrue("No property should be set", mic.getProperty("myVar") == null);
        }
    }

    @Test
    public void testNamingExceptionIsHandled() throws Exception {
        NamingException ne = new NamingException("Simulated failure");
        SimpleInitialContextFactory factory = new SimpleInitialContextFactory(ne);

        try (JndiHelper ignored = new JndiHelper(factory)) {
            SimpleContext ctx = new SimpleContext();
            RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);
            ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
            InsertFromJNDIModel model = createModel("java:comp/env/missing", "myVar", "local");

            handler.detachedHandle(mic, model);

            assertTrue("Expected an error about failed lookup",
                    handler.errors.stream().anyMatch(s -> s.contains("Failed to lookup JNDI env-entry")));
            assertTrue("No info messages should be produced", handler.infos.isEmpty());
        }
    }

    @Test
    public void testScopeStringConversion() {
        // Verify that the stringToScope conversion works for all defined scopes.
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(ctx, null);
        assertNotNull("Factory method should return a non‑null handler", handler);
        assertTrue("Returned handler should be an instance of InsertFromJNDIModelHandler",
                handler instanceof InsertFromJNDIModelHandler);
    }
}
