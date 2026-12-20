package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import javax.naming.Context as JndiContext;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandlerTest {

    /* ----------------------------------------------------------------------
     * Minimal implementations of Logback interfaces that are required for the
     * tests.  They are deliberately tiny – only the methods that are exercised
     * by InsertFromJNDIModelHandler are given real behaviour.
     * ---------------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records every {@link Status}. */
    static class RecordingStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods are not used by the tests; they are stubs.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void reset() {}
    }

    /** Minimal {@link Context} implementation that only supports property handling
     *  and status manager retrieval. */
    static class MinimalContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* ----------------------------------------------------------------------
     * JNDI support – a tiny in‑memory JNDI implementation that is discovered
     * via the standard JNDI factory mechanism.
     * ---------------------------------------------------------------------- */

    /** Simple JNDI {@link Context} that stores name‑to‑value mappings. */
    static class SimpleJndiContext implements JndiContext {

        private final Map<String, Object> bindings = new HashMap<>();

        SimpleJndiContext(Map<String, Object> initial) {
            if (initial != null) {
                bindings.putAll(initial);
            }
        }

        /** Register a name/value pair that will be returned by {@link #lookup}. */
        void bind(String name, Object value) {
            bindings.put(name, value);
        }

        @Override
        public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not bound: " + name);
            }
            Object o = bindings.get(name);
            if (o instanceof NamingException) {
                throw (NamingException) o;
            }
            return o;
        }

        // ------------------------------------------------------------------
        // The remaining Context methods are not required for the tests and are
        // therefore implemented as stubs that throw UnsupportedOperationException.
        // ------------------------------------------------------------------
        @Override public Object addToEnvironment(String propName, Object propVal) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?, ?> getEnvironment() { throw new UnsupportedOperationException(); }
        @Override public void close() {}
        @Override public String getNameInNamespace() { return ""; }
        @Override public NamingEnumeration<NameClassPair> list(String name) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(String name) { throw new UnsupportedOperationException(); }
        @Override public Object lookup(Name name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(Name name) { throw new UnsupportedOperationException(); }
        @Override public void bind(Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void unbind(Name name) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) { throw new UnsupportedOperationException(); }
        @Override public void rename(Name oldName, Name newName) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(Name name) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(Name name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(Name name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal, boolean ignore) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName, boolean ignore) { throw new UnsupportedOperationException(); }
        @Override public Object lookup(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public Object lookup(String name, Object param) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name, Object param) { throw new UnsupportedOperationException(); }
        @Override public void bind(Name name, Object obj, Object param) { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj, Object param) { throw new UnsupportedOperationException(); }
        @Override public void rebind(Name name, Object obj, Object param) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj, Object param) { throw new UnsupportedOperationException(); }
        @Override public void unbind(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name, Object param) { throw new UnsupportedOperationException(); }
        @Override public void rename(Name oldName, Name newName, Object param) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName, Object param) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name, Object param) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(Name name, Object param) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name, Object param) { throw new UnsupportedOperationException(); }
    }

    /** Factory that returns the {@link SimpleJndiContext}. */
    public static class SimpleJndiContextFactory implements InitialContextFactory {
        // The map is shared between tests; each test can populate it before
        // invoking the handler.
        static Map<String, Object> bindings = new HashMap<>();

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return new SimpleJndiContext(bindings);
        }
    }

    private MinimalContext logbackContext;
    private ModelInterpretationContext mic;
    private InsertFromJNDIModelHandler handler;

    @Before
    public void setUp() {
        // Ensure the JNDI factory points to our simple implementation.
        System.setProperty(javax.naming.Context.INITIAL_CONTEXT_FACTORY,
                SimpleJndiContextFactory.class.getName());

        // Clear any previous bindings.
        SimpleJndiContextFactory.bindings.clear();

        logbackContext = new MinimalContext();
        mic = new ModelInterpretationContext(logbackContext);
        handler = new InsertFromJNDIModelHandler(logbackContext);
    }

    /** Helper that creates a model with the supplied attributes. */
    private InsertFromJNDIModel makeModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    /** Retrieves the first status message recorded by the context. */
    private String firstStatusMessage() {
        List<Status> list = ((RecordingStatusManager) logbackContext.getStatusManager()).statuses;
        assertFalse("No status messages recorded", list.isEmpty());
        return list.get(0).getMessage();
    }

    @Test
    public void testMissingEnvEntryNameReportsError() throws Exception {
        InsertFromJNDIModel model = makeModel(null, "someKey", "local");
        handler.handle(mic, model);
        assertEquals("[" + InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR + "] missing", firstStatusMessage());
    }

    @Test
    public void testMissingAsKeyReportsError() throws Exception {
        InsertFromJNDIModel model = makeModel("java:comp/env/foo", null, "local");
        handler.handle(mic, model);
        assertEquals("[" + InsertFromJNDIModel.AS_ATTR + "] missing", firstStatusMessage());
    }

    @Test
    public void testLookupSuccessSetsPropertyAndLogsInfo() throws Exception {
        // Arrange JNDI binding
        SimpleJndiContextFactory.bindings.put("java:comp/env/foo", "barValue");

        InsertFromJNDIModel model = makeModel("java:comp/env/foo", "myVar", "local");
        handler.handle(mic, model);

        // Verify the property was set in the MIC (LOCAL scope)
        assertEquals("barValue", mic.getProperty("myVar"));

        // Verify an informational status was generated
        String msg = firstStatusMessage();
        assertTrue(msg.contains("Setting variable [myVar] to [barValue] in [LOCAL] scope"));
    }

    @Test
    public void testLookupReturnsNullOrEmptyReportsError() throws Exception {
        // Bind a null value (simulates a missing JNDI entry)
        SimpleJndiContextFactory.bindings.put("java:comp/env/empty", null);

        InsertFromJNDIModel model = makeModel("java:comp/env/empty", "myVar", "local");
        handler.handle(mic, model);

        // No property should be set
        assertNull(mic.getProperty("myVar"));

        // Error status should mention null or empty value
        String msg = firstStatusMessage();
        assertTrue(msg.contains("[java:comp/env/empty] has null or empty value"));
    }

    @Test
    public void testNamingExceptionIsHandledGracefully() throws Exception {
        // Bind a NamingException to be thrown by the JNDI lookup
        SimpleJndiContextFactory.bindings.put("java:comp/env/bad", new NamingException("boom"));

        InsertFromJNDIModel model = makeModel("java:comp/env/bad", "myVar", "local");
        handler.handle(mic, model);

        // Property must not be set
        assertNull(mic.getProperty("myVar"));

        // Expect an error status about the failed lookup
        String msg = firstStatusMessage();
        assertTrue(msg.contains("Failed to lookup JNDI env-entry [java:comp/env/bad]"));
    }

    @Test
    public void testScopeStringIsConvertedProperly() throws Exception {
        SimpleJndiContextFactory.bindings.put("java:comp/env/foo", "baz");

        InsertFromJNDIModel model = makeModel("java:comp/env/foo", "myVar", "system");
        handler.handle(mic, model);

        // SYSTEM scope stores the value in the underlying Logback Context
        assertEquals("baz", logbackContext.getProperty("myVar"));
        // Local scope must *not* have the property
        assertNull(mic.getProperty("myVar"));
    }
}
