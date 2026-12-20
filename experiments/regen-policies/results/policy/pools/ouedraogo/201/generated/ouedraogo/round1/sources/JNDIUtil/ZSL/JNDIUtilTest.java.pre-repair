package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /**
     * Simple {@link Context} implementation used only for unit‑testing.
     * It stores bindings in a {@link HashMap} and implements the minimal
     * methods required by {@link JNDIUtil}.
     */
    private static class TestContext implements Context {

        private final Map<String, Object> bindings = new HashMap<>();

        /** Bind a name to an object – used by the tests. */
        public void bind(String name, Object obj) throws NamingException {
            if (bindings.containsKey(name)) {
                throw new NamingException("Name already bound: " + name);
            }
            bindings.put(name, obj);
        }

        @Override
        public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not found: " + name);
            }
            return bindings.get(name);
        }

        // --------------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented to satisfy the interface contract.
        // --------------------------------------------------------------------
        @Override public Object lookup(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.Name composeName(javax.naming.Name name, javax.naming.Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?, ?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException { /* nothing to clean up */ }
        @Override public String getNameInNamespace() throws NamingException { return ""; }
    }

    /**
     * Minimal {@link InitialContextFactory} that always returns a fresh {@link TestContext}
     * instance.  This allows us to control the JNDI environment without any external
     * dependencies.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new TestContext();
        }
    }

    private static final String VALID_JNDI_NAME = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myObject";

    /** Store the original system property so we can restore it after the test. */
    private String originalFactoryProperty;

    @Before
    public void setUpFactoryProperty() {
        originalFactoryProperty = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, TestInitialContextFactory.class.getName());
    }

    @After
    public void restoreFactoryProperty() {
        if (originalFactoryProperty != null) {
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, originalFactoryProperty);
        } else {
            System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
        }
    }

    // --------------------------------------------------------------------
    //  Tests for getInitialContext()
    // --------------------------------------------------------------------
    @Test
    public void testGetInitialContextNoArgs() throws Exception {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        assertTrue("Should be instance of TestContext", ctx instanceof TestContext);
    }

    @Test
    public void testGetInitialContextWithProperties() throws Exception {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, TestInitialContextFactory.class.getName());

        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("Context created with properties must not be null", ctx);
        assertTrue("Should be instance of TestContext", ctx instanceof TestContext);
    }

    // --------------------------------------------------------------------
    //  Tests for jndiNameSecurityCheck()
    // --------------------------------------------------------------------
    @Test
    public void testJndiNameSecurityCheckValid() throws Exception {
        // Should pass without throwing an exception
        JNDIUtil.jndiNameSecurityCheck(CoreConstants.JNDI_JAVA_NAMESPACE + "some/name");
    }

    @Test(expected = NamingException.class)
    public void testJndiNameSecurityCheckInvalid() throws Exception {
        JNDIUtil.jndiNameSecurityCheck("invalid:name");
    }

    @Test
    public void testJndiNameSecurityCheckMessage() {
        String badName = "badName";
        try {
            JNDIUtil.jndiNameSecurityCheck(badName);
            fail("Expected NamingException");
        } catch (NamingException e) {
            assertTrue("Message must contain restriction prefix",
                    e.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
            assertTrue("Message must contain the offending name", e.getMessage().contains(badName));
        }
    }

    // --------------------------------------------------------------------
    //  Tests for lookupObject()
    // --------------------------------------------------------------------
    @Test
    public void testLookupObjectReturnsNullWhenContextIsNull() throws Exception {
        Object result = JNDIUtil.lookupObject(null, VALID_JNDI_NAME);
        assertNull("Result must be null when context is null", result);
    }

    @Test
    public void testLookupObjectReturnsNullWhenNameIsNullOrBlank() throws Exception {
        TestContext ctx = new TestContext();
        assertNull(JNDIUtil.lookupObject(ctx, null));
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        assertNull(JNDIUtil.lookupObject(ctx, "   "));
    }

    @Test(expected = NamingException.class)
    public void testLookupObjectRejectsInvalidJndiName() throws Exception {
        TestContext ctx = new TestContext();
        JNDIUtil.lookupObject(ctx, "invalid:name");
    }

    @Test
    public void testLookupObjectSuccessfulLookup() throws Exception {
        TestContext ctx = new TestContext();
        String expected = "testValue";
        ctx.bind(VALID_JNDI_NAME, expected);

        Object result = JNDIUtil.lookupObject(ctx, VALID_JNDI_NAME);
        assertEquals("Lookup should return the bound object", expected, result);
    }

    // --------------------------------------------------------------------
    //  Tests for lookupString()
    // --------------------------------------------------------------------
    @Test
    public void testLookupStringReturnsString() throws Exception {
        TestContext ctx = new TestContext();
        String expected = "hello world";
        ctx.bind(VALID_JNDI_NAME, expected);

        String result = JNDIUtil.lookupString(ctx, VALID_JNDI_NAME);
        assertEquals("Should return the bound string", expected, result);
    }

    @Test(expected = ClassCastException.class)
    public void testLookupStringThrowsWhenNotString() throws Exception {
        TestContext ctx = new TestContext();
        ctx.bind(VALID_JNDI_NAME, Integer.valueOf(42));

        // The cast inside lookupString will fail
        JNDIUtil.lookupString(ctx, VALID_JNDI_NAME);
    }
}
