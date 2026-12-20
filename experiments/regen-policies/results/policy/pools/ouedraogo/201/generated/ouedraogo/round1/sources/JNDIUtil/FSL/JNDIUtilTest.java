package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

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
     * Simple in‑memory implementation of {@link Context}.  It only supports the
     * operations needed for the tests (bind and lookup); all other methods throw
     * {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> bindings = new HashMap<>();

        public void bind(String name, Object obj) throws NamingException {
            bindings.put(name, obj);
        }

        @Override
        public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not bound: " + name);
            }
            return bindings.get(name);
        }

        // -----------------------------------------------------------------
        // The rest of the Context contract is not required for the unit tests.
        // They are implemented to satisfy the interface but simply throw.
        // -----------------------------------------------------------------
        @Override public Object lookup(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(String name, String[] attrIds) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(javax.naming.Name name, String[] attrIds) { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, int mod_op, javax.naming.directory.Attributes attrs) { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(javax.naming.Name name, int mod_op, javax.naming.directory.Attributes attrs) { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, javax.naming.directory.ModificationItem[] mods) { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(javax.naming.Name name, javax.naming.directory.ModificationItem[] mods) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.DirContext getSchema(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.DirContext getSchema(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void addToEnvironment(String propName, Object propVal) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?,?> getEnvironment() { throw new UnsupportedOperationException(); }
        @Override public void close() { /* nothing to close */ }
        @Override public String getNameInNamespace() { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(javax.naming.Name name) { throw new UnsupportedOperationException(); }
    }

    /**
     * Factory used by {@link InitialContext} to obtain a {@link SimpleContext}
     * instance.  The factory is deliberately tiny – it ignores the supplied
     * environment and always returns a fresh {@link SimpleContext}.
     */
    public static class SimpleContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleContext();
        }
    }

    private static final String ORIGINAL_FACTORY = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);

    @Before
    public void setUpFactoryProperty() {
        // Ensure that the default InitialContextFactory points to our test factory.
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, SimpleContextFactory.class.getName());
    }

    @After
    public void restoreFactoryProperty() {
        if (ORIGINAL_FACTORY != null) {
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, ORIGINAL_FACTORY);
        } else {
            System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
        }
    }

    // -----------------------------------------------------------------
    // Tests for getInitialContext()
    // -----------------------------------------------------------------
    @Test
    public void testGetInitialContext_NoProperties() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        assertTrue("Should be an instance of SimpleContext", ctx instanceof SimpleContext);
    }

    @Test
    public void testGetInitialContext_WithProperties() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, SimpleContextFactory.class.getName());
        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("InitialContext with env should not be null", ctx);
        assertTrue("Should be an instance of SimpleContext", ctx instanceof SimpleContext);
    }

    // -----------------------------------------------------------------
    // Tests for jndiNameSecurityCheck()
    // -----------------------------------------------------------------
    @Test
    public void testJndiNameSecurityCheck_ValidName() throws NamingException {
        String valid = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/test";
        // Should not throw
        JNDIUtil.jndiNameSecurityCheck(valid);
    }

    @Test
    public void testJndiNameSecurityCheck_InvalidName() {
        String invalid = "invalid/name";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalid);
            fail("Expected NamingException for name not starting with JNDI namespace");
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
            assertTrue(e.getMessage().contains(invalid));
        }
    }

    // -----------------------------------------------------------------
    // Tests for lookupObject()
    // -----------------------------------------------------------------
    @Test
    public void testLookupObject_NullContextReturnsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "any");
        assertNull(result);
    }

    @Test
    public void testLookupObject_NullOrEmptyNameReturnsNull() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        assertNull(JNDIUtil.lookupObject(ctx, null));
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        assertNull(JNDIUtil.lookupObject(ctx, "   "));
    }

    @Test
    public void testLookupObject_NameFailsSecurityCheck() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String badName = "bad/name";
        try {
            JNDIUtil.lookupObject(ctx, badName);
            fail("Expected NamingException due to security check");
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
        }
    }

    @Test
    public void testLookupObject_SuccessfulLookup() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myObject";
        String expected = "myValue";
        ctx.bind(name, expected);

        Object result = JNDIUtil.lookupObject(ctx, name);
        assertNotNull(result);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    // Tests for lookupString()
    // -----------------------------------------------------------------
    @Test
    public void testLookupString_SuccessfulLookup() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myString";
        String expected = "hello";
        ctx.bind(name, expected);

        String result = JNDIUtil.lookupString(ctx, name);
        assertEquals(expected, result);
    }

    @Test
    public void testLookupString_NullResult() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/absent";

        // No binding for this name – lookupObject will return null, which should be cast to null.
        String result = JNDIUtil.lookupString(ctx, name);
        assertNull(result);
    }

    @Test
    public void testLookupString_InvalidNameThrows() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String badName = "no/java/prefix";
        try {
            JNDIUtil.lookupString(ctx, badName);
            fail("Expected NamingException because name does not start with JNDI namespace");
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
        }
    }
}
