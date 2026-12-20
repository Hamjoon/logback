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
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import javax.naming.*;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;

/**
 * Minimal {@link Context} implementation used only for the tests.
 */
class SimpleContext implements Context {

    private final SimpleStatusManager statusManager = new SimpleStatusManager();
    private final Map<String, String> properties = new HashMap<>();
    private final Map<String, Object> objects = new HashMap<>();
    private String name = "testContext";

    @Override public StatusManager getStatusManager() { return statusManager; }
    @Override public Object getObject(String key) { return objects.get(key); }
    @Override public void putObject(String key, Object value) { objects.put(key, value); }
    @Override public String getProperty(String key) { return properties.get(key); }
    @Override public void putProperty(String key, String value) { properties.put(key, value); }
    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = name; }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
    @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
    @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
    @Override public void register(LifeCycle component) {}
    @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
    @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
}

/**
 * Minimal {@link StatusManager} that records the {@link Status} objects.
 */
class SimpleStatusManager implements StatusManager {

    private final List<Status> statuses = new ArrayList<>();

    @Override public void add(Status status) { statuses.add(status); }
    // The rest of the methods are not needed for the tests – provide no‑op implementations.
    @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
    @Override public void addInfo(String msg) {}
    @Override public void addInfo(String msg, Throwable ex) {}
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}
    @Override public void add(Status status) {}
    @Override public void addInfo(Status status) {}
    @Override public void addWarn(Status status) {}
    @Override public void addError(Status status) {}
    @Override public void addAll(List<Status> statusList) {}
    @Override public void addAll(StatusManager other) {}
    @Override public void reset() {}
    @Override public void addOnConsoleListener(OnConsoleListener listener) {}
    @Override public void removeOnConsoleListener(OnConsoleListener listener) {}
}

/**
 * Minimal {@link Status} implementation – only the message is required for assertions.
 */
class SimpleStatus implements Status {

    private final String message;

    SimpleStatus(String message) { this.message = message; }

    @Override public String getMessage() { return message; }
    @Override public int getLevel() { return 0; }
    @Override public Throwable getThrowable() { return null; }
    @Override public long getTimeStamp() { return System.currentTimeMillis(); }
    @Override public String getOrigin() { return null; }
    @Override public void add(Status status) {}
}

/**
 * Simple JNDI {@link Context} implementation backed by a map.
 */
class SimpleJndiContext implements javax.naming.Context {

    private final Map<String, Object> bindings = new HashMap<>();

    void bind(String name, Object obj) { bindings.put(name, obj); }

    @Override public Object lookup(String name) throws NamingException {
        if (!bindings.containsKey(name)) {
            throw new NameNotFoundException("Name [" + name + "] not bound");
        }
        return bindings.get(name);
    }

    // The remaining methods are not used in the tests – throw UnsupportedOperationException.
    @Override public Object lookup(Name name) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void bind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void bind(String name, Object obj) throws NamingException { bind(name, obj); }
    @Override public void rebind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void unbind(Name name) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void rename(Name oldName, Name newName) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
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
    @Override public Name composeName(Name name, Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
    @Override public Hashtable<?,?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
    @Override public void close() throws NamingException {}
    @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
}

/**
 * JNDI {@link InitialContextFactory} that returns our {@link SimpleJndiContext}.
 */
public class SimpleInitialContextFactory implements InitialContextFactory {
    private static final SimpleJndiContext CONTEXT = new SimpleJndiContext();

    public static SimpleJndiContext getContext() { return CONTEXT; }

    @Override public Context getInitialContext(Hashtable<?,?> environment) {
        return CONTEXT;
    }
}

/**
 * Test class for {@link InsertFromJNDIModelHandler}.
 */
public class InsertFromJNDIModelHandlerTest {

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private InsertFromJNDIModelHandler createHandler() {
        SimpleContext ctx = new SimpleContext();
        return new InsertFromJNDIModelHandler(ctx);
    }

    private ModelInterpretationContext createMic() {
        SimpleContext ctx = new SimpleContext();
        return new ModelInterpretationContext(ctx);
    }

    private InsertFromJNDIModel createModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    private List<String> getErrorMessages(InsertFromJNDIModelHandler handler) {
        SimpleStatusManager sm = (SimpleStatusManager) ((ContextAwareBase) handler).getContext().getStatusManager();
        List<String> msgs = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            msgs.add(s.getMessage());
        }
        return msgs;
    }

    // -------------------------------------------------------------------------
    // 1. Constructor test
    // -------------------------------------------------------------------------
    @Test
    public void testConstructorCreatesInstance() {
        InsertFromJNDIModelHandler handler = createHandler();
        assertNotNull("Handler should be instantiated", handler);
    }

    // -------------------------------------------------------------------------
    // 2. makeInstance static factory test
    // -------------------------------------------------------------------------
    @Test
    public void testMakeInstanceReturnsCorrectType() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mhb = InsertFromJNDIModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return InsertFromJNDIModelHandler", mhb instanceof InsertFromJNDIModelHandler);
    }

    // -------------------------------------------------------------------------
    // 3. handle() delegates to detachedHandle()
    // -------------------------------------------------------------------------
    @Test
    public void testHandleDelegatesToDetachedHandle() throws Exception {
        // Prepare JNDI environment – bind a value for the env entry name.
        SimpleInitialContextFactory.getContext().bind("java:comp/env/myEntry", "myValue");

        // Ensure the JNDI factory is used.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, SimpleInitialContextFactory.class.getName());

        InsertFromJNDIModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic();

        InsertFromJNDIModel model = createModel("java:comp/env/myEntry", "myVar", "LOCAL");

        handler.handle(mic, model);

        List<String> msgs = getErrorMessages(handler);
        // Expect an INFO message about setting the variable.
        boolean foundInfo = msgs.stream().anyMatch(m -> m.contains("Setting variable [myVar] to [myValue]"));
        assertTrue("Info about successful property setting should be present", foundInfo);
    }

    // -------------------------------------------------------------------------
    // 4. detachedHandle – missing envEntryName
    // -------------------------------------------------------------------------
    @Test
    public void testDetachedHandleMissingEnvEntryName() {
        InsertFromJNDIModelHandler handler = createHandler();
        ContextAwarePropertyContainer capc = createMic(); // MIC implements the interface
        InsertFromJNDIModel model = createModel("", "someKey", "LOCAL"); // empty envEntryName

        handler.detachedHandle(capc, model);

        List<String> msgs = getErrorMessages(handler);
        assertTrue("Should contain missing envEntryName error", msgs.stream()
                .anyMatch(m -> m.contains("[" + InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR + "] missing")));
        // No lookup should have been attempted – ensure no info about setting variable.
        assertFalse("Should not contain info about setting variable", msgs.stream()
                .anyMatch(m -> m.contains("Setting variable")));
    }

    // -------------------------------------------------------------------------
    // 5. detachedHandle – missing AS attribute
    // -------------------------------------------------------------------------
    @Test
    public void testDetachedHandleMissingAsAttribute() {
        InsertFromJNDIModelHandler handler = createHandler();
        ContextAwarePropertyContainer capc = createMic();
        InsertFromJNDIModel model = createModel("someEnv", "", "LOCAL"); // empty as

        handler.detachedHandle(capc, model);

        List<String> msgs = getErrorMessages(handler);
        assertTrue("Should contain missing AS error", msgs.stream()
                .anyMatch(m -> m.contains("[" + InsertFromJNDIModel.AS_ATTR + "] missing")));
        assertFalse("Should not contain info about setting variable", msgs.stream()
                .anyMatch(m -> m.contains("Setting variable")));
    }

    // -------------------------------------------------------------------------
    // 6. detachedHandle – both attributes missing
    // -------------------------------------------------------------------------
    @Test
    public void testDetachedHandleBothAttributesMissing() {
        InsertFromJNDIModelHandler handler = createHandler();
        ContextAwarePropertyContainer capc = createMic();
        InsertFromJNDIModel model = createModel("", "", "LOCAL");

        handler.detachedHandle(capc, model);

        List<String> msgs = getErrorMessages(handler);
        long errorCount = msgs.stream()
                .filter(m -> m.contains("missing"))
                .count();
        assertEquals("Two missing‑attribute errors expected", 2, errorCount);
    }

    // -------------------------------------------------------------------------
    // 7. detachedHandle – JNDI lookup returns empty string
    // -------------------------------------------------------------------------
    @Test
    public void testDetachedHandleLookupReturnsEmptyString() throws Exception {
        SimpleInitialContextFactory.getContext().bind("java:comp/env/emptyEntry", "   "); // spaces only

        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, SimpleInitialContextFactory.class.getName());

        InsertFromJNDIModelHandler handler = createHandler();
        ContextAwarePropertyContainer capc = createMic();
        InsertFromJNDIModel model = createModel("java:comp/env/emptyEntry", "myVar", "LOCAL");

        handler.detachedHandle(capc, model);

        List<String> msgs = getErrorMessages(handler);
        assertTrue("Should contain error about null or empty JNDI value",
                msgs.stream().anyMatch(m -> m.contains("[java:comp/env/emptyEntry] has null or empty value")));
    }

    // -------------------------------------------------------------------------
    // 8. detachedHandle – NamingException during lookup
    // -------------------------------------------------------------------------
    @Test
    public void testDetachedHandleNamingException() throws Exception {
        // Remove the factory property so that JNDIUtil.getInitialContext() throws NamingException.
        System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);

        InsertFromJNDIModelHandler handler = createHandler();
        ContextAwarePropertyContainer capc = createMic();
        InsertFromJNDIModel model = createModel("java:comp/env/doesNotExist", "myVar", "LOCAL");

        handler.detachedHandle(capc, model);

        List<String> msgs = getErrorMessages(handler);
        assertTrue("Should contain error about failed JNDI lookup",
                msgs.stream().anyMatch(m -> m.contains("Failed to lookup JNDI env-entry [java:comp/env/doesNotExist]")));
    }

    // -------------------------------------------------------------------------
    // 9. detachedHandle – successful lookup with custom scope
    // -------------------------------------------------------------------------
    @Test
    public void testDetachedHandleSuccessfulLookupWithContextScope() throws Exception {
        SimpleInitialContextFactory.getContext().bind("java:comp/env/ctxEntry", "ctxValue");
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, SimpleInitialContextFactory.class.getName());

        InsertFromJNDIModelHandler handler = createHandler();
        ContextAwarePropertyContainer capc = createMic();
        InsertFromJNDIModel model = createModel("java:comp/env/ctxEntry", "myCtxVar", "CONTEXT");

        handler.detachedHandle(capc, model);

        List<String> msgs = getErrorMessages(handler);
        boolean infoFound = msgs.stream()
                .anyMatch(m -> m.contains("Setting variable [myCtxVar] to [ctxValue] in [CONTEXT] scope"));
        assertTrue("Info about setting variable with CONTEXT scope should be present", infoFound);
    }

    // -------------------------------------------------------------------------
    // Clean up after tests that modify system properties
    // -------------------------------------------------------------------------
    @org.junit.After
    public void tearDown() {
        System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
    }
}
