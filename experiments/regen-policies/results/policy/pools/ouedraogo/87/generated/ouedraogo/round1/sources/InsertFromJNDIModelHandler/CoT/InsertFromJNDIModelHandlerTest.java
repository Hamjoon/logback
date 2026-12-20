package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.naming.*;
import javax.naming.spi.InitialContextFactory;
import java.util.*;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * A very small {@link Context} implementation that stores bindings in a map.
     */
    static class SimpleContext implements Context {

        private final Map<String, Object> bindings = new HashMap<>();

        void bind(String name, Object obj) {
            bindings.put(name, obj);
        }

        @Override
        public Object lookup(Name name) throws NamingException {
            return lookup(name.toString());
        }

        @Override
        public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NameNotFoundException(name);
            }
            return bindings.get(name);
        }

        // -----------------------------------------------------------------
        // The rest of the Context API is not needed for the tests – we
        // provide no‑op implementations.
        // -----------------------------------------------------------------
        @Override public void bind(Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void rebind(Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void rebind(String name, Object obj) throws NamingException { bind(name, obj); }
        @Override public void unbind(Name name) throws NamingException { bindings.remove(name.toString()); }
        @Override public void unbind(String name) throws NamingException { bindings.remove(name); }
        @Override public void rename(Name oldName, Name newName) throws NamingException { }
        @Override public void rename(String oldName, String newName) throws NamingException { }
        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { return null; }
        @Override public NamingEnumeration<NameClassPair> list(String name) throws NamingException { return null; }
        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { return null; }
        @Override public NamingEnumeration<Binding> listBindings(String name) throws NamingException { return null; }
        @Override public void destroySubcontext(Name name) throws NamingException { }
        @Override public void destroySubcontext(String name) throws NamingException { }
        @Override public Context createSubcontext(Name name) throws NamingException { return null; }
        @Override public Context createSubcontext(String name) throws NamingException { return null; }
        @Override public Object lookupLink(Name name) throws NamingException { return null; }
        @Override public Object lookupLink(String name) throws NamingException { return null; }
        @Override public NameParser getNameParser(Name name) throws NamingException { return null; }
        @Override public NameParser getNameParser(String name) throws NamingException { return null; }
        @Override public Name composeName(Name name, Name prefix) throws NamingException { return null; }
        @Override public String composeName(String name, String prefix) throws NamingException { return null; }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }
        @Override public Hashtable<?, ?> getEnvironment() throws NamingException { return null; }
        @Override public void close() throws NamingException { }
        @Override public String getNameInNamespace() throws NamingException { return null; }
    }

    /**
     * InitialContextFactory that always returns the same {@link SimpleContext}
     * instance.  The factory is registered via the system property
     * {@code java.naming.factory.initial}.
     */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        static final SimpleContext SINGLETON = new SimpleContext();

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) {
            return SINGLETON;
        }
    }

    /**
     * Minimal {@link Context} implementation that supplies a {@link StatusManager}
     * which records the messages added via {@code addInfo}/{@code addError}.
     */
    static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /**
     * Very small {@link StatusManager} that only records messages.
     */
    static class TestStatusManager implements StatusManager {

        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) {
            // Status implementations are not needed – we just store the message.
            if (status.getLevel() == Status.INFO) {
                infos.add(status.getMessage());
            } else if (status.getLevel() == Status.ERROR) {
                errors.add(status.getMessage());
            }
        }

        // -----------------------------------------------------------------
        // The other StatusManager methods are not required for the tests.
        // -----------------------------------------------------------------
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg); }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public boolean isErrorFree() { return errors.isEmpty(); }
        @Override public void add(StatusListener listener) { }
        @Override public void remove(StatusListener listener) { }
        @Override public void addListener(StatusListener listener) { }
        @Override public void removeListener(StatusListener listener) { }
        @Override public void addInfo(String msg, Object... args) { }
        @Override public void addWarn(String msg, Object... args) { }
        @Override public void addError(String msg, Object... args) { }
    }

    /**
     * Subclass of the class under test that captures the messages passed to
     * {@code addInfo}/{@code addError} so that assertions can be made.
     */
    static class CapturingInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {

        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        CapturingInsertFromJNDIModelHandler(Context ctx) {
            super(ctx);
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

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                         */
    /* --------------------------------------------------------------------- */

    private static final String ORIGINAL_FACTORY = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);

    @BeforeClass
    public static void setUpJndiFactory() {
        // Register our simple factory so that JNDIUtil.getInitialContext()
        // returns the SimpleContext we control.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                SimpleInitialContextFactory.class.getName());
    }

    @AfterClass
    public static void restoreJndiFactory() {
        if (ORIGINAL_FACTORY == null) {
            System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
        } else {
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, ORIGINAL_FACTORY);
        }
    }

    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new TestContext());
    }

    private InsertFromJNDIModel newModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    /* --------------------------------------------------------------------- */
    /* 1. Constructor & basic metadata tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndSupportedModelClass() {
        TestContext ctx = new TestContext();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(ctx);
        assertNotNull(handler);
        assertEquals(InsertFromJNDIModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        TestContext ctx = new TestContext();
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof InsertFromJNDIModelHandler);
        assertEquals(InsertFromJNDIModelHandler.class, handler.getClass());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Validation error paths (missing attributes)                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleMissingEnvEntryName() throws Exception {
        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        InsertFromJNDIModel model = newModel(null, "someVar", "LOCAL");
        handler.handle(mic, model);

        assertTrue(handler.errors.stream().anyMatch(m -> m.contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR)));
        assertTrue(handler.errors.stream().anyMatch(m -> m.contains("missing")));
    }

    @Test
    public void testHandleMissingAsAttribute() throws Exception {
        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        InsertFromJNDIModel model = newModel("java:comp/env/myEntry", null, "LOCAL");
        handler.handle(mic, model);

        assertTrue(handler.errors.stream().anyMatch(m -> m.contains(InsertFromJNDIModel.AS_ATTR)));
        assertTrue(handler.errors.stream().anyMatch(m -> m.contains("missing")));
    }

    @Test
    public void testHandleMultipleMissingAttributesStopsEarly() throws Exception {
        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        InsertFromJNDIModel model = newModel("", "", "LOCAL");
        handler.handle(mic, model);

        // Two errors – one for each missing attribute
        assertEquals(2, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        assertTrue(handler.errors.get(1).contains(InsertFromJNDIModel.AS_ATTR));
    }

    /* --------------------------------------------------------------------- */
    /* 3. JNDI lookup edge cases                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleLookupReturnsEmptyString() throws Exception {
        // Bind a name with an empty string value
        SimpleInitialContextFactory.SINGLETON.bind("java:comp/env/empty", "");

        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        InsertFromJNDIModel model = newModel("java:comp/env/empty", "myVar", "LOCAL");
        handler.handle(mic, model);

        // Expect an error about null or empty value
        assertTrue(handler.errors.stream().anyMatch(m -> m.contains("null or empty value")));
    }

    @Test
    public void testHandleSuccessfulLookupSetsProperty() throws Exception {
        // Bind a proper value
        SimpleInitialContextFactory.SINGLETON.bind("java:comp/env/greeting", "HelloWorld");

        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        InsertFromJNDIModel model = newModel("java:comp/env/greeting", "myGreeting", "LOCAL");
        handler.handle(mic, model);

        // No errors should be recorded
        assertTrue(handler.errors.isEmpty());

        // An info message about setting the variable must be present
        assertTrue(handler.infos.stream()
                .anyMatch(m -> m.contains("Setting variable [myGreeting]") && m.contains("HelloWorld")));

        // The property should be available in the MIC (LOCAL scope stores it in the MIC)
        assertEquals("HelloWorld", mic.getProperty("myGreeting"));
    }

    @Test
    public void testHandleNamingExceptionIsHandledGracefully() throws Exception {
        // Do NOT bind the name – lookup will throw NameNotFoundException
        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        InsertFromJNDIModel model = newModel("java:comp/env/doesNotExist", "someVar", "LOCAL");
        handler.handle(mic, model);

        // Expect a specific error about failing to lookup JNDI env-entry
        assertTrue(handler.errors.stream()
                .anyMatch(m -> m.contains("Failed to lookup JNDI env-entry [java:comp/env/doesNotExist]")));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Scope handling edge case (unknown scope string)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleWithUnknownScopeStringFallsBackToNullScope() throws Exception {
        // Bind a value – the lookup itself will succeed.
        SimpleInitialContextFactory.SINGLETON.bind("java:comp/env/unknownScope", "value123");

        CapturingInsertFromJNDIModelHandler handler = new CapturingInsertFromJNDIModelHandler(new TestContext());
        ModelInterpretationContext mic = newMic();

        // Provide a bogus scope string; ActionUtil.stringToScope returns null for unknown values.
        InsertFromJNDIModel model = newModel("java:comp/env/unknownScope", "varX", "BOGUS_SCOPE");
        handler.handle(mic, model);

        // The handler should still set the property (Scope null is treated as LOCAL by PropertyModelHandlerHelper)
        assertTrue(handler.errors.isEmpty());
        assertEquals("value123", mic.getProperty("varX"));
    }
}
