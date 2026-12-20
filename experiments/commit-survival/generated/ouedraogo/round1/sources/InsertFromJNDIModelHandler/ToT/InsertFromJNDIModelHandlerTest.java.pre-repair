package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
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

    /** --------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  ----------------------------------------------------------------- */

    /** Simple in‑memory implementation of {@link StatusManager} that records
     *  every {@link Status} added to it. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The real StatusManager interface contains many more methods; they are
        // not required for the tests, so we provide no‑op implementations.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statusList); }
    }

    /** Minimal {@link Context} implementation required for the handler.
     *  It only stores properties and a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simpleContext"; }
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
    }

    /** Very small JNDI {@link JndiContext} that keeps bindings in a map. */
    private static class SimpleJndiContext implements JndiContext {
        private final Map<String, Object> bindings = new HashMap<>();

        /** Bind a name to a value – used by the test set‑up. */
        void bind(String name, Object value) {
            bindings.put(name, value);
        }

        @Override public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new javax.naming.NameNotFoundException("Name [" + name + "] not bound");
            }
            return bindings.get(name);
        }

        // The remaining methods are not needed for the tests – they are
        // implemented as no‑ops or simple stubs.
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void rebind(String name, Object obj) throws NamingException { bind(name, obj); }
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void unbind(String name) throws NamingException { bindings.remove(name); }
        @Override public void unbind(javax.naming.Name name) throws NamingException { bindings.remove(name.toString()); }
        @Override public void rename(String oldName, String newName) throws NamingException {
            Object v = bindings.remove(oldName);
            if (v != null) bindings.put(newName, v);
        }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { rename(oldName.toString(), newName.toString()); }
        @Override public javax.naming.directory.Attributes getAttributes(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(String name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(javax.naming.Name name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, int mod_op, javax.naming.directory.Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(javax.naming.Name name, int mod_op, javax.naming.directory.Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, javax.naming.directory.ModificationItem[] mods) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(javax.naming.Name name, javax.naming.directory.ModificationItem[] mods) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.DirContext createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.DirContext createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.Context createSubcontext(javax.naming.Name name, javax.naming.directory.Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.Context createSubcontext(String name, javax.naming.directory.Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) throws NamingException { return lookup(name); }
        @Override public Object lookupLink(javax.naming.Name name) throws NamingException { return lookup(name.toString()); }
        @Override public javax.naming.NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> listBindings(javax.naming.Name name, boolean b) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.Binding> listBindings(String name, boolean b) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() {}
        @Override public String getNameInNamespace() { return ""; }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(javax.naming.Name name, boolean b) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(String name, boolean b) throws NamingException { throw new UnsupportedOperationException(); }
    }

    /** Factory used by {@link InitialContext} to obtain our {@link SimpleJndiContext}. */
    public static class SimpleJndiContextFactory implements InitialContextFactory {
        private static final SimpleJndiContext CONTEXT = new SimpleJndiContext();

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return CONTEXT;
        }

        /** Helper for the test to expose the underlying context. */
        static SimpleJndiContext getContext() {
            return CONTEXT;
        }
    }

    private SimpleContext testContext;
    private ModelInterpretationContext mic;
    private InsertFromJNDIModelHandler handler;

    /** --------------------------------------------------------------------
     *  Test life‑cycle
     *  ----------------------------------------------------------------- */
    @Before
    public void setUp() {
        // Install our JNDI factory so that JNDIUtil.getInitialContext() returns the
        // in‑memory SimpleJndiContext.
        System.setProperty(javax.naming.InitialContext.INITIAL_CONTEXT_FACTORY,
                SimpleJndiContextFactory.class.getName());

        testContext = new SimpleContext();
        mic = new ModelInterpretationContext(testContext);
        handler = new InsertFromJNDIModelHandler(testContext);
    }

    @After
    public void tearDown() {
        // Clean the system property to avoid side effects on other tests.
        System.clearProperty(javax.naming.InitialContext.INITIAL_CONTEXT_FACTORY);
    }

    /** --------------------------------------------------------------------
     *  Helper to retrieve the collected status messages.
     *  ----------------------------------------------------------------- */
    private List<String> getStatusMessages() {
        SimpleStatusManager sm = (SimpleStatusManager) testContext.getStatusManager();
        List<String> msgs = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            try {
                java.lang.reflect.Method m = s.getClass().getMethod("getMessage");
                msgs.add((String) m.invoke(s));
            } catch (Exception e) {
                // If the concrete Status implementation does not expose getMessage(),
                // fall back to toString().
                msgs.add(s.toString());
            }
        }
        return msgs;
    }

    /** --------------------------------------------------------------------
     *  1️⃣  Missing *envEntryName* attribute – handler must add an error and
     *      stop processing (no JNDI lookup performed).
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_MissingEnvEntryName_AddsError() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("");          // empty -> treated as missing
        model.setAs("someKey");
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        List<String> msgs = getStatusMessages();
        assertTrue("Expected an error about missing ENV_ENTRY_NAME_ATTR",
                msgs.stream().anyMatch(m -> m.contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR)));
        // No further messages (no info about setting variable)
        assertFalse("Should not contain info messages", msgs.stream().anyMatch(m -> m.startsWith("Setting variable")));
    }

    /** --------------------------------------------------------------------
     *  2️⃣  Missing *as* attribute – handler must add an error and stop processing.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_MissingAs_AddsError() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("java:comp/env/test");
        model.setAs("");                     // empty -> missing
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        List<String> msgs = getStatusMessages();
        assertTrue("Expected an error about missing AS_ATTR",
                msgs.stream().anyMatch(m -> m.contains(InsertFromJNDIModel.AS_ATTR)));
        assertFalse("Should not contain info messages", msgs.stream().anyMatch(m -> m.startsWith("Setting variable")));
    }

    /** --------------------------------------------------------------------
     *  3️⃣  Both required attributes missing – two errors must be reported.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_BothAttributesMissing_TwoErrors() throws Exception {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(null);
        model.setAs(null);
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        List<String> msgs = getStatusMessages();
        long errorCount = msgs.stream()
                .filter(m -> m.contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR) ||
                             m.contains(InsertFromJNDIModel.AS_ATTR))
                .count();
        assertEquals("Two distinct error messages expected", 2, errorCount);
    }

    /** --------------------------------------------------------------------
     *  4️⃣  JNDI lookup returns a **null or empty** string – handler adds an
     *      error but does not set the property.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_EmptyLookup_AddsError() throws Exception {
        // Bind the name to an empty string.
        SimpleJndiContextFactory.getContext().bind("java:comp/env/empty", "");

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("java:comp/env/empty");
        model.setAs("myVar");
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        List<String> msgs = getStatusMessages();
        assertTrue("Expected error about null or empty JNDI value",
                msgs.stream().anyMatch(m -> m.contains("null or empty value")));

        // Property must NOT have been set.
        assertNull("Property should not be present when JNDI value is empty",
                mic.getCopyOfPropertyMap().get("myVar"));
    }

    /** --------------------------------------------------------------------
     *  5️⃣  Normal flow – JNDI lookup succeeds, property is set and an info
     *      message is recorded.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_SuccessfulLookup_SetsPropertyAndLogsInfo() throws Exception {
        // Bind a non‑empty value.
        SimpleJndiContextFactory.getContext().bind("java:comp/env/greeting", "HelloWorld");

        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("java:comp/env/greeting");
        model.setAs("greetingVar");
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        // Verify that the property is now present in the MIC's property map.
        String stored = mic.getCopyOfPropertyMap().get("greetingVar");
        assertEquals("Property value must match the JNDI lookup result", "HelloWorld", stored);

        // Verify that an info message was added.
        List<String> msgs = getStatusMessages();
        assertTrue("Expected an info message about setting the variable",
                msgs.stream().anyMatch(m -> m.contains("Setting variable [greetingVar] to [HelloWorld]")));
    }

    /** --------------------------------------------------------------------
     *  6️⃣  JNDI lookup throws a {@link NamingException} – handler must add an
     *      error message.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_LookupThrowsNamingException_AddsError() throws Exception {
        // Do NOT bind the name – lookup will raise NameNotFoundException
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("java:comp/env/doesNotExist");
        model.setAs("unusedVar");
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        List<String> msgs = getStatusMessages();
        assertTrue("Expected error about failed JNDI lookup",
                msgs.stream().anyMatch(m -> m.contains("Failed to lookup JNDI env-entry")));
    }
}
