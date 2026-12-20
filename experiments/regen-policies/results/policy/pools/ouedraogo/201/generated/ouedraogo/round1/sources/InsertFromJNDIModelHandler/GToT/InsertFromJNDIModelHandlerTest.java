package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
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

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  ---------------------------------------------------------------------*/

    /** Simple in‑memory JNDI Context. Only the lookup(String) operation is
     *  required for the tests; all other methods throw
     *  {@link UnsupportedOperationException}. */
    public static class SimpleJndiContext implements JndiContext {
        private final Map<String, Object> map;

        public SimpleJndiContext(Map<String, Object> map) {
            this.map = new HashMap<>(map);
        }

        @Override
        public Object lookup(String name) throws NamingException {
            if (!map.containsKey(name)) {
                throw new NamingException("Name [" + name + "] not bound");
            }
            return map.get(name);
        }

        // --------------------------------------------------------------------
        // The remaining Context methods are not used by InsertFromJNDIModelHandler.
        // They are implemented only to satisfy the interface contract.
        // --------------------------------------------------------------------
        @Override public Object lookup(Name name) throws NamingException { throw new UnsupportedOperationException(); }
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
        @Override public void close() throws NamingException { /* no‑op */ }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
    }

    /** InitialContextFactory that returns a {@link SimpleJndiContext}. The map
     *  used by the context can be changed between tests via the static
     *  {@code currentBindings} field. */
    public static class TestInitialContextFactory implements InitialContextFactory {
        static volatile Map<String, Object> currentBindings = Collections.emptyMap();

        @Override
        public JndiContext getInitialContext(Hashtable<?, ?> environment) {
            return new SimpleJndiContext(currentBindings);
        }
    }

    /** A concrete handler that records every call to {@code addError} and
     *  {@code addInfo}. This allows the tests to assert on the messages that
     *  the handler produces without needing a real {@link StatusManager}. */
    public static class RecordingInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        final List<String> errorMessages = new ArrayList<>();
        final List<String> infoMessages  = new ArrayList<>();

        public RecordingInsertFromJNDIModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }
    }

    private static final String SYSTEM_PROPERTY_FACTORY = "java.naming.factory.initial";
    private String originalFactoryProperty;

    @Before
    public void setUp() {
        // Preserve the original JNDI factory system property (if any)
        originalFactoryProperty = System.getProperty(SYSTEM_PROPERTY_FACTORY);
        System.setProperty(SYSTEM_PROPERTY_FACTORY, TestInitialContextFactory.class.getName());
        // Ensure a clean binding map before each test
        TestInitialContextFactory.currentBindings = Collections.emptyMap();
    }

    @After
    public void tearDown() {
        // Restore original factory property
        if (originalFactoryProperty != null) {
            System.setProperty(SYSTEM_PROPERTY_FACTORY, originalFactoryProperty);
        } else {
            System.clearProperty(SYSTEM_PROPERTY_FACTORY);
        }
        TestInitialContextFactory.currentBindings = Collections.emptyMap();
    }

    /** -----------------------------------------------------------------------
     *  1.  Public API extraction (used by the assertions below)
     *  ---------------------------------------------------------------------*/

    // The public methods of InsertFromJNDIModelHandler are:
    //   - InsertFromJNDIModelHandler(Context context)
    //   - static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    //   - Class<InsertFromJNDIModel> getSupportedModelClass()
    //   - void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    //   - void detachedHandle(ContextAwarePropertyContainer capc, InsertFromJNDIModel ifjm)

    /** -----------------------------------------------------------------------
     *  2.  Basic tests for each public method
     *  ---------------------------------------------------------------------*/

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        Context dummyContext = new SimpleJndiContext(Collections.emptyMap()); // any Context works
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(dummyContext, null);
        assertTrue(handler instanceof InsertFromJNDIModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context dummyContext = new SimpleJndiContext(Collections.emptyMap());
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(dummyContext);
        assertEquals(InsertFromJNDIModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleDelegatesToDetachedHandle() throws Exception {
        // Use a subclass that records whether detachedHandle was invoked
        class DelegatingHandler extends InsertFromJNDIModelHandler {
            boolean detachedCalled = false;

            DelegatingHandler(Context ctx) { super(ctx); }

            @Override
            public void detachedHandle(ContextAwarePropertyContainer capc, InsertFromJNDIModel ifjm) {
                detachedCalled = true;
            }
        }

        Context dummyContext = new SimpleJndiContext(Collections.emptyMap());
        DelegatingHandler handler = new DelegatingHandler(dummyContext);
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        model.setEnvEntryName("my/name");
        model.setAs("myProp");
        model.setScopeStr("local");

        try {
            handler.handle(mic, model);
        } catch (ModelHandlerException e) {
            fail("handle should not throw when delegatedHandle does not");
        }
        assertTrue("detachedHandle should have been called", handler.detachedCalled);
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests for detachedHandle()
     *  ---------------------------------------------------------------------*/

    private InsertFromJNDIModel createModel(String envEntryName, String as, String scopeStr) {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setEnvEntryName(envEntryName);
        m.setAs(as);
        m.setScopeStr(scopeStr);
        return m;
    }

    @Test
    public void testDetachedHandleMissingEnvEntryName() {
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel(null, "propKey", "local");

        handler.detachedHandle(handler, model);
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
    }

    @Test
    public void testDetachedHandleMissingAsAttribute() {
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel("jndi/name", null, "local");

        handler.detachedHandle(handler, model);
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains(InsertFromJNDIModel.AS_ATTR));
    }

    @Test
    public void testDetachedHandleBothAttributesMissing() {
        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel(null, null, "local");

        handler.detachedHandle(handler, model);
        // Two distinct error messages are expected
        assertEquals(2, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        assertTrue(handler.errorMessages.get(1).contains(InsertFromJNDIModel.AS_ATTR));
    }

    @Test
    public void testDetachedHandleSuccessfulLookup() {
        // Prepare JNDI binding
        String jndiName = "my/env/entry";
        String jndiValue = "resolvedValue";
        TestInitialContextFactory.currentBindings = Collections.singletonMap(jndiName, jndiValue);

        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel(jndiName, "myProp", "local");

        handler.detachedHandle(handler, model);

        // No error should be recorded
        assertTrue(handler.errorMessages.isEmpty());

        // An info message describing the successful set must be present
        assertEquals(1, handler.infoMessages.size());
        String info = handler.infoMessages.get(0);
        assertTrue(info.contains("Setting variable [myProp] to [resolvedValue]"));
        assertTrue(info.contains(Scope.LOCAL.name()));
    }

    @Test
    public void testDetachedHandleLookupReturnsEmptyString() {
        String jndiName = "empty/value";
        TestInitialContextFactory.currentBindings = Collections.singletonMap(jndiName, "");

        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel(jndiName, "propKey", "local");

        handler.detachedHandle(handler, model);

        // Expect an error about null or empty value
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("has null or empty value"));
        // No info messages should be emitted
        assertTrue(handler.infoMessages.isEmpty());
    }

    @Test
    public void testDetachedHandleNamingExceptionIsHandled() {
        // No binding for the requested name – SimpleJndiContext will throw NamingException
        String missingName = "does/not/exist";
        TestInitialContextFactory.currentBindings = Collections.emptyMap();

        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel(missingName, "propKey", "local");

        handler.detachedHandle(handler, model);

        // The handler must record a lookup‑failure error
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("Failed to lookup JNDI env-entry"));
        assertTrue(handler.errorMessages.get(0).contains(missingName));
        // No info messages should be produced
        assertTrue(handler.infoMessages.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  4.  Additional sanity test – verify that the scope string is parsed
     *      correctly and influences the info message.
     *  ---------------------------------------------------------------------*/

    @Test
    public void testDetachedHandleWithDifferentScope() {
        String jndiName = "some/name";
        String jndiValue = "val";
        TestInitialContextFactory.currentBindings = Collections.singletonMap(jndiName, jndiValue);

        RecordingInsertFromJNDIModelHandler handler = new RecordingInsertFromJNDIModelHandler(null);
        InsertFromJNDIModel model = createModel(jndiName, "someKey", "system"); // use "system" scope

        handler.detachedHandle(handler, model);

        assertTrue(handler.errorMessages.isEmpty());
        assertEquals(1, handler.infoMessages.size());
        String info = handler.infoMessages.get(0);
        // The string representation of the parsed scope (SYSTEM) must appear
        assertTrue(info.contains("SYSTEM"));
    }
}
