package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.naming.NamingException;
import javax.naming.Context as JndiContext;
import javax.naming.Name;
import javax.naming.NameParser;
import javax.naming.NamingEnumeration;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.spi.InitialContextFactory;
import java.util.*;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandlerTest {

    /*** Minimal implementation of the Logback {@link Context} interface ***/
    private static class MinimalContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectStore = new HashMap<>();
        private String name = "minimal";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        // The remaining methods are not used by the tests and return defaults / throw UnsupportedOperationException
        @Override public Object getObject(String key, Object defaultValue) { return objectMap.getOrDefault(key, defaultValue); }
        @Override public void putObjectIfAbsent(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void clearObjectMap() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /*** Simple JNDI {@link javax.naming.Context} that resolves names from a map ***/
    private static class SimpleJndiContext implements JndiContext {

        private final Map<String, String> bindings;

        SimpleJndiContext(Map<String, String> bindings) {
            this.bindings = bindings;
        }

        @Override public Object lookup(Name name) throws NamingException { return lookup(name.toString()); }
        @Override public Object lookup(String name) throws NamingException {
            String value = bindings.get(name);
            if (value == null) {
                throw new NamingException("Name [" + name + "] not bound");
            }
            return value;
        }

        // All other methods are not needed for the test – they throw UnsupportedOperationException
        @Override public void bind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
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
        @Override public Hashtable<?, ?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException {}
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Attributes getAttributes(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Attributes getAttributes(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Attributes getAttributes(Name name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Attributes getAttributes(String name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(Name name, int mod_op, Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, int mod_op, Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(Name name, ModificationItem[] mods) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, ModificationItem[] mods) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(Name name, Object obj, Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj, Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(Name name, Object obj, Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj, Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public DirContext getDirContext() { throw new UnsupportedOperationException(); }
    }

    /*** InitialContextFactory that returns our {@link SimpleJndiContext} ***/
    public static class TestInitialContextFactory implements InitialContextFactory {
        private static final Map<String, String> BINDINGS = new HashMap<>();

        static void addBinding(String name, String value) {
            BINDINGS.put(name, value);
        }

        static void clearBindings() {
            BINDINGS.clear();
        }

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return new SimpleJndiContext(BINDINGS);
        }
    }

    /*** Subclass of the handler that records messages instead of delegating to a StatusManager ***/
    private static class RecordingInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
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

    private static final String FACTORY_PROPERTY = "java.naming.factory.initial";
    private String originalFactoryProperty;

    @Before
    public void setUp() {
        // Preserve any existing factory setting
        originalFactoryProperty = System.getProperty(FACTORY_PROPERTY);
        System.setProperty(FACTORY_PROPERTY, TestInitialContextFactory.class.getName());
        TestInitialContextFactory.clearBindings();
    }

    @After
    public void tearDown() {
        // Restore original setting
        if (originalFactoryProperty != null) {
            System.setProperty(FACTORY_PROPERTY, originalFactoryProperty);
        } else {
            System.clearProperty(FACTORY_PROPERTY);
        }
        TestInitialContextFactory.clearBindings();
    }

    private InsertFromJNDIModel createModel(String envEntryName, String as, String scope) {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName(envEntryName);
        model.setAs(as);
        model.setScopeStr(scope);
        return model;
    }

    @Test
    public void testMissingAttributes() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);

        // Both required attributes are missing (null)
        InsertFromJNDIModel model = createModel(null, null, "LOCAL");
        handler.handle(mic, model);

        assertEquals(2, handler.errors.size());
        assertTrue(handler.errors.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        assertTrue(handler.errors.get(1).contains(InsertFromJNDIModel.AS_ATTR));
        // No info messages should be produced
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testLookupReturnsEmptyValue() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);

        // Bind a name to an empty string to trigger the “null or empty value” branch
        TestInitialContextFactory.addBinding("java:comp/env/empty", "");

        InsertFromJNDIModel model = createModel("java:comp/env/empty", "myVar", "LOCAL");
        handler.handle(mic, model);

        // Expect an error about null/empty value but no info about setting the variable
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("has null or empty value"));
        assertTrue(handler.infos.isEmpty());
    }

    @Test
    public void testSuccessfulLookupAndPropertySet() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);

        // Normal successful lookup
        TestInitialContextFactory.addBinding("java:comp/env/myEntry", "myValue");

        InsertFromJNDIModel model = createModel("java:comp/env/myEntry", "myVar", "LOCAL");
        handler.handle(mic, model);

        // No errors should be recorded
        assertTrue(handler.errors.isEmpty());

        // An info message describing the successful variable setting must be present
        assertEquals(1, handler.infos.size());
        String info = handler.infos.get(0);
        assertTrue(info.contains("Setting variable [myVar] to [myValue]"));
        assertTrue(info.contains("LOCAL"));
    }

    @Test
    public void testLookupThrowsNamingException() throws Exception {
        // Use a factory that deliberately throws NamingException when creating the initial context
        final String badFactoryClass = BadInitialContextFactory.class.getName();
        System.setProperty(FACTORY_PROPERTY, badFactoryClass);

        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(ctx);

        InsertFromJNDIModel model = createModel("java:comp/env/anything", "myVar", "LOCAL");
        handler.handle(mic, model);

        // The handler should capture the NamingException and log an error
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("Failed to lookup JNDI env-entry"));
        assertTrue(handler.infos.isEmpty());
    }

    /*** InitialContextFactory that throws a NamingException to simulate lookup failure ***/
    public static class BadInitialContextFactory implements InitialContextFactory {
        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("Simulated failure");
        }
    }
}
