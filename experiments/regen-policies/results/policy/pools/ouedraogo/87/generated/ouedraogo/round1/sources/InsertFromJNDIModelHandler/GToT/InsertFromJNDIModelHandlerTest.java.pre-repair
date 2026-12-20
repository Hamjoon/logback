package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.Context as JndiContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link InsertFromJNDIModelHandler}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public API extraction and basic sanity checks.</li>
 *   <li>Normal execution path (successful JNDI lookup).</li>
 *   <li>Edge cases – missing attributes, empty JNDI value.</li>
 *   <li>Exception handling – JNDI lookup throwing {@link NamingException}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; all collaborators are real, lightweight
 * implementations created solely for the purpose of the tests.
 */
public class InsertFromJNDIModelHandlerTest {

    /** Simple {@link Context} implementation that records status messages. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that stores the last info and error messages. */
    private static class SimpleStatusManager implements StatusManager {
        private String lastInfo;
        private String lastError;

        @Override public void add(Status status) {
            if (status instanceof InfoStatus) {
                lastInfo = status.getMessage();
            } else if (status instanceof ErrorStatus) {
                lastError = status.getMessage();
            }
        }

        @Override public void addInfo(String msg) { lastInfo = msg; }
        @Override public void addInfo(String msg, Throwable ex) { lastInfo = msg; }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { lastError = msg; }
        @Override public void addError(String msg, Throwable ex) { lastError = msg; }

        // The remaining methods are not needed for the tests.
        @Override public int getLevel() { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return null; }
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
    }

    /** Minimal {@link ModelInterpretationContext} that returns the input string unchanged for substitutions. */
    private static class SimpleModelInterpretationContext extends ModelInterpretationContext {
        public SimpleModelInterpretationContext(Context context) {
            super(context);
        }

        @Override
        public String subst(String ref) {
            // No variable substitution needed for the tests.
            return ref;
        }
    }

    /** Simple JNDI {@link javax.naming.Context} backed by a map. */
    private static class SimpleJndiContext implements JndiContext {
        private final Map<String, Object> bindings = new HashMap<>();

        void bind(String name, Object obj) { bindings.put(name, obj); }

        @Override public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not bound: " + name);
            }
            return bindings.get(name);
        }

        // All other methods are no‑ops or throw UnsupportedOperationException.
        @Override public Object lookup(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) { bind(name, obj); }
        @Override public void rebind(Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) { bind(name, obj); }
        @Override public void unbind(Name name) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) { bindings.remove(name); }
        @Override public void rename(Name oldName, Name newName) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(Name name) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(String name) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name) { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(String name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(Name name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(Name name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(Name name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(Name name) { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(String name) { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?, ?> getEnvironment() { throw new UnsupportedOperationException(); }
        @Override public void close() {}
        @Override public String getNameInNamespace() { throw new UnsupportedOperationException(); }
    }

    /** {@link InitialContextFactory} that supplies {@link SimpleJndiContext}. */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        static final SimpleJndiContext CONTEXT = new SimpleJndiContext();

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return CONTEXT;
        }
    }

    private SimpleContext testContext;
    private SimpleModelInterpretationContext mic;
    private InsertFromJNDIModelHandler handler;

    @Before
    public void setUp() {
        testContext = new SimpleContext();
        mic = new SimpleModelInterpretationContext(testContext);
        handler = new InsertFromJNDIModelHandler(testContext);
        // Ensure JNDI uses our SimpleInitialContextFactory
        System.setProperty("java.naming.factory.initial", SimpleInitialContextFactory.class.getName());
    }

    @After
    public void tearDown() {
        // Clean the system property to avoid side‑effects for other tests.
        System.clearProperty("java.naming.factory.initial");
        // Reset stored statuses.
        ((SimpleStatusManager) testContext.getStatusManager()).lastInfo = null;
        ((SimpleStatusManager) testContext.getStatusManager()).lastError = null;
    }

    /** -------------------------------------------------------------------------
     *  1. PUBLIC API DISCOVERY & BASIC SANITY
     *  -------------------------------------------------------------------------
     */

    @Test
    public void testConstructorAndSupportedModelClass() {
        assertNotNull(handler);
        // The protected method is reachable because we are in the same package.
        assertEquals(InsertFromJNDIModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        ModelHandlerBase instance = InsertFromJNDIModelHandler.makeInstance(testContext, mic);
        assertTrue(instance instanceof InsertFromJNDIModelHandler);
        // The created instance should hold the same context we supplied.
        assertEquals(testContext, ((InsertFromJNDIModelHandler) instance).getContext());
    }

    /** -------------------------------------------------------------------------
     *  2. HANDLE METHOD – VALIDATION ERRORS
     *  -------------------------------------------------------------------------
     */

    private InsertFromJNDIModel buildModel(String envEntryName, String asKey, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(asKey);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testHandleMissingEnvEntryName() throws Exception {
        InsertFromJNDIModel model = buildModel(null, "myKey", "local");
        handler.handle(mic, model);
        SimpleStatusManager sm = (SimpleStatusManager) testContext.getStatusManager();
        assertNotNull(sm.lastError);
        assertTrue(sm.lastError.contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        assertTrue(sm.lastError.contains("missing"));
    }

    @Test
    public void testHandleMissingAsAttribute() throws Exception {
        InsertFromJNDIModel model = buildModel("jndi/name", null, "local");
        handler.handle(mic, model);
        SimpleStatusManager sm = (SimpleStatusManager) testContext.getStatusManager();
        assertNotNull(sm.lastError);
        assertTrue(sm.lastError.contains(InsertFromJNDIModel.AS_ATTR));
        assertTrue(sm.lastError.contains("missing"));
    }

    /** -------------------------------------------------------------------------
     *  3. HANDLE METHOD – SUCCESSFUL JNDI LOOKUP
     *  -------------------------------------------------------------------------
     */

    @Test
    public void testHandleSuccessfulLookup() throws Exception {
        // Arrange JNDI binding
        SimpleInitialContextFactory.CONTEXT.bind("my/jndi/name", "theValue");

        InsertFromJNDIModel model = buildModel("my/jndi/name", "myProp", "local");
        handler.handle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) testContext.getStatusManager();
        assertNotNull(sm.lastInfo);
        assertTrue(sm.lastInfo.contains("Setting variable [myProp] to [theValue]"));
        assertTrue(sm.lastInfo.contains("LOCAL"));
    }

    /** -------------------------------------------------------------------------
     *  4. HANDLE METHOD – EMPTY VALUE FROM JNDI
     *  -------------------------------------------------------------------------
     */

    @Test
    public void testHandleLookupReturnsEmptyString() throws Exception {
        SimpleInitialContextFactory.CONTEXT.bind("empty/jndi", "");

        InsertFromJNDIModel model = buildModel("empty/jndi", "someKey", "system");
        handler.handle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) testContext.getStatusManager();
        assertNotNull(sm.lastError);
        assertTrue(sm.lastError.contains("has null or empty value"));
        assertTrue(sm.lastError.contains("empty/jndi"));
    }

    /** -------------------------------------------------------------------------
     *  5. HANDLE METHOD – NAMINGEXCEPTION DURING LOOKUP
     *  -------------------------------------------------------------------------
     */

    /**
     * A special InitialContextFactory that always throws {@link NamingException}
     * when {@code getInitialContext} is invoked.  It is installed only for this
     * test method.
     */
    public static class ThrowingInitialContextFactory implements InitialContextFactory {
        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("forced failure");
        }
    }

    @Test
    public void testHandleNamingException() throws Exception {
        // Switch to the throwing factory for this test only.
        System.setProperty("java.naming.factory.initial", ThrowingInitialContextFactory.class.getName());

        InsertFromJNDIModel model = buildModel("any/name", "anyKey", "local");
        handler.handle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) testContext.getStatusManager();
        assertNotNull(sm.lastError);
        assertTrue(sm.lastError.contains("Failed to lookup JNDI env-entry"));
        assertTrue(sm.lastError.contains("any/name"));
    }

}
