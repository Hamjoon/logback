package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.NamingException;
import javax.naming.Context as JndiContext;
import javax.naming.Name;
import javax.naming.NameClassPair;
import javax.naming.NameParser;
import javax.naming.NamingEnumeration;
import javax.naming.spi.InitialContextFactory;
import java.util.Collections;
import java.util.Hashtable;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.*;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link InsertFromJNDIModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>validation of required attributes (env‑entry‑name, as)</li>
 *   <li>successful JNDI lookup and property insertion</li>
 *   <li>empty JNDI value handling</li>
 *   <li>JNDI lookup failure (NamingException)</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete classes that are
 * either part of the supplied API or the JDK.  A tiny in‑process JNDI
 * provider is installed via {@code java.naming.factory.initial} so that
 * {@link JNDIUtil#getInitialContext()} returns a controllable {@link JndiContext}
 * implementation.
 */
public class InsertFromJNDIModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /*  Minimal infrastructure required by the Logback classes               */
    /* --------------------------------------------------------------------- */

    /** Very small {@link StatusManager} implementation – it just records messages. */
    static class MinimalStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void add(Status status, int level) { statusList.add(status); }
        @Override public void addInfo(String msg) { /* ignore */ }
        @Override public void addInfo(String msg, Throwable ex) { /* ignore */ }
        @Override public void addWarn(String msg) { /* ignore */ }
        @Override public void addWarn(String msg, Throwable ex) { /* ignore */ }
        @Override public void addError(String msg) { /* ignore */ }
        @Override public void addError(String msg, Throwable ex) { /* ignore */ }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        // The remaining methods (if any) are defaulted by the interface or are not used.
    }

    /** Minimal {@link Context} implementation – only the methods used by the
     *  code under test are given real behaviour; everything else is a no‑op. */
    static class MinimalContext extends ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final MinimalStatusManager statusManager = new MinimalStatusManager();
        private String name = "minimal-context";
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduler; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator seq) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent event) { /* no‑op */ }
        // The default methods introduced in Java 8 are automatically handled.
    }

    /* --------------------------------------------------------------------- */
    /*  Tiny in‑process JNDI provider                                         */
    /* --------------------------------------------------------------------- */

    /** Simple {@link javax.naming.Context} that stores String bindings. */
    static class SimpleJndiContext implements JndiContext {
        private final Map<String, Object> bindings = new HashMap<>();
        private final String nameToFail; // if non‑null, lookup of this name throws NamingException

        SimpleJndiContext() {
            this.nameToFail = null;
        }

        SimpleJndiContext(String nameToFail) {
            this.nameToFail = nameToFail;
        }

        void bind(String name, Object value) {
            bindings.put(name, value);
        }

        // -----------------------------------------------------------------
        // Only the methods used by JNDIUtil are implemented realistically.
        // The rest throw UnsupportedOperationException – they are never hit.
        // -----------------------------------------------------------------
        @Override public Object lookup(Name name) throws NamingException {
            return lookup(name.toString());
        }

        @Override public Object lookup(String name) throws NamingException {
            if (nameToFail != null && nameToFail.equals(name)) {
                throw new NamingException("forced failure for [" + name + "]");
            }
            return bindings.get(name);
        }

        @Override public void bind(Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void bind(String name, Object obj) throws NamingException { bind(name, obj); }

        // ----- the remaining Context methods are irrelevant for the test -----
        @Override public void close() throws NamingException { }
        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(Name oldName, Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(Name name, Attributes matchingAttributes) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(String name, Attributes matchingAttributes) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(Name name, Attributes matchingAttributes, String[] attributesToReturn) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(String name, Attributes matchingAttributes, String[] attributesToReturn) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(Name name, String filter, SearchControls cons) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(String name, String filter, SearchControls cons) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(Name name, String filterExpr, Object[] filterArgs, SearchControls cons) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> search(String name, String filterExpr, Object[] filterArgs, SearchControls cons) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?,?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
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
        @Override public Object getObjectInstance(Object obj, Name name, Context nameCtx, Hashtable<?,?> environment) throws Exception { throw new UnsupportedOperationException(); }
    }

    /** {@link InitialContextFactory} that returns the {@link SimpleJndiContext}. */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        private final SimpleJndiContext context;

        public SimpleInitialContextFactory() {
            // default context – no forced failures
            this.context = new SimpleJndiContext();
        }

        public SimpleInitialContextFactory(SimpleJndiContext ctx) {
            this.context = ctx;
        }

        @Override public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return context;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test fixture preparation                                            */
    /* --------------------------------------------------------------------- */

    private static final String FACTORY_PROPERTY = "java.naming.factory.initial";

    private String previousFactoryProperty;

    @Before
    public void setUpFactoryProperty() {
        // Preserve any existing factory setting so we can restore it later.
        previousFactoryProperty = System.getProperty(FACTORY_PROPERTY);
    }

    @After
    public void restoreFactoryProperty() {
        if (previousFactoryProperty != null) {
            System.setProperty(FACTORY_PROPERTY, previousFactoryProperty);
        } else {
            System.clearProperty(FACTORY_PROPERTY);
        }
    }

    /** Helper to create a fresh {@link ModelInterpretationContext}. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new MinimalContext());
    }

    /** Helper to create a model with the given attributes. */
    private InsertFromJNDIModel newModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scopeStr);
        return model;
    }

    /* --------------------------------------------------------------------- */
    /*  1. Validation – missing env‑entry‑name                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHandle_missingEnvEntryName_reportsErrorAndStops() throws Exception {
        // Arrange
        InsertFromJNDIModel model = newModel(null, "myKey", "local");
        ModelInterpretationContext mic = newMic();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(new MinimalContext());

        // Act
        handler.handle(mic, model);

        // Assert – the property must not be set and an error must have been recorded.
        assertNull("No property should be injected when env‑entry name is missing",
                mic.getProperty("myKey"));
        assertTrue("At least one error status should be present",
                ((MinimalStatusManager) ((MinimalContext) mic.getContext()).getStatusManager())
                        .getCopyOfStatusList().size() >= 1);
    }

    /* --------------------------------------------------------------------- */
    /*  2. Validation – missing 'as' attribute                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHandle_missingAsAttribute_reportsErrorAndStops() throws Exception {
        // Arrange
        InsertFromJNDIModel model = newModel("some/name", null, "local");
        ModelInterpretationContext mic = newMic();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(new MinimalContext());

        // Act
        handler.handle(mic, model);

        // Assert
        assertNull("No property should be injected when 'as' attribute is missing",
                mic.getProperty(null));
        assertTrue("An error status should have been logged",
                ((MinimalStatusManager) ((MinimalContext) mic.getContext()).getStatusManager())
                        .getCopyOfStatusList().size() >= 1);
    }

    /* --------------------------------------------------------------------- */
    /*  3. Successful lookup and property insertion (LOCAL scope)            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHandle_successfulLookup_setsPropertyInLocalScope() throws Exception {
        // Arrange – install a SimpleInitialContextFactory that returns a context
        // containing the desired binding.
        SimpleJndiContext jndiCtx = new SimpleJndiContext();
        jndiCtx.bind("my/jndi/name", "theValue");
        System.setProperty(FACTORY_PROPERTY, SimpleInitialContextFactory.class.getName());

        // The factory will be instantiated by JNDIUtil; we need to make sure it uses
        // the context we prepared.  To achieve that we store the context in a static
        // field that the factory can read.
        SimpleInitialContextFactory factory = new SimpleInitialContextFactory(jndiCtx);
        // Register the factory via a thread‑local trick – the JNDI spec looks up the
        // class name, creates a new instance via the default constructor, therefore
        // we cannot inject our prepared context directly.  As a workaround we store the
        // context in a static holder that the factory reads.
        SimpleInitialContextFactoryHolder.setFactory(factory);

        InsertFromJNDIModel model = newModel("my/jndi/name", "myKey", "local");
        ModelInterpretationContext mic = newMic();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(new MinimalContext());

        // Act
        handler.handle(mic, model);

        // Assert – the property should be present in the MIC's property map.
        assertEquals("The value returned from JNDI must be stored under the 'as' key",
                "theValue", mic.getProperty("myKey"));
    }

    /* --------------------------------------------------------------------- */
    /*  4. JNDI lookup returns an empty string – should log an error         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHandle_lookupReturnsEmptyString_logsErrorAndDoesNotSetProperty() throws Exception {
        // Arrange – JNDI entry exists but the value is empty.
        SimpleJndiContext jndiCtx = new SimpleJndiContext();
        jndiCtx.bind("empty/name", "   "); // spaces only – treated as empty by OptionHelper
        System.setProperty(FACTORY_PROPERTY, SimpleInitialContextFactory.class.getName());
        SimpleInitialContextFactory factory = new SimpleInitialContextFactory(jndiCtx);
        SimpleInitialContextFactoryHolder.setFactory(factory);

        InsertFromJNDIModel model = newModel("empty/name", "emptyKey", "local");
        ModelInterpretationContext mic = newMic();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(new MinimalContext());

        // Act
        handler.handle(mic, model);

        // Assert
        assertNull("Property must not be set when the JNDI value is empty",
                mic.getProperty("emptyKey"));
        assertTrue("An error status should have been recorded for empty JNDI value",
                ((MinimalStatusManager) ((MinimalContext) mic.getContext()).getStatusManager())
                        .getCopyOfStatusList().size() >= 1);
    }

    /* --------------------------------------------------------------------- */
    /*  5. JNDI lookup throws NamingException – handler must swallow it   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testHandle_lookupThrowsNamingException_logsErrorAndContinues() throws Exception {
        // Arrange – configure the context to throw on the specific name.
        SimpleJndiContext jndiCtx = new SimpleJndiContext("bad/name");
        System.setProperty(FACTORY_PROPERTY, SimpleInitialContextFactory.class.getName());
        SimpleInitialContextFactory factory = new SimpleInitialContextFactory(jndiCtx);
        SimpleInitialContextFactoryHolder.setFactory(factory);

        InsertFromJNDIModel model = newModel("bad/name", "badKey", "local");
        ModelInterpretationContext mic = newMic();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(new MinimalContext());

        // Act
        handler.handle(mic, model);

        // Assert – property must not be set; an error must have been recorded.
        assertNull("Property must not be set when JNDI throws NamingException",
                mic.getProperty("badKey"));
        assertTrue("An error status should have been recorded for the NamingException",
                ((MinimalStatusManager) ((MinimalContext) mic.getContext()).getStatusManager())
                        .getCopyOfStatusList().size() >= 1);
    }

    /* --------------------------------------------------------------------- */
    /*  Helper to bridge the static factory lookup used by JNDIUtil.          */
    /* --------------------------------------------------------------------- */
    public static class SimpleInitialContextFactoryHolder {
        private static SimpleInitialContextFactory factory;

        public static void setFactory(SimpleInitialContextFactory f) {
            factory = f;
        }

        public static SimpleInitialContextFactory getFactory() {
            return factory;
        }
    }

    /**
     * A tiny wrapper that makes {@link SimpleInitialContextFactory} delegate to the
     * holder's instance.  The JNDI spec creates a new instance via the no‑arg
     * constructor, therefore we expose a static field that the constructor can
     * read.
     */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        public SimpleInitialContextFactory() {
            // No‑arg constructor required by JNDI.
        }

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            SimpleInitialContextFactory holder = SimpleInitialContextFactoryHolder.getFactory();
            if (holder != null) {
                return holder.getInitialContext(environment);
            }
            // Fallback – empty context (won't be used in our tests).
            return new SimpleJndiContext();
        }
    }
}
