package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /**
     * A minimal in‑memory {@link Context} implementation used only for the purpose of
     * exercising {@link JNDIUtil#lookupObject(javax.naming.Context, String)} and
     * {@link JNDIUtil#lookupString(javax.naming.Context, String)}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> bindings = new HashMap<>();

        /** Bind a name to an object – used by the test cases. */
        void bind(String name, Object obj) {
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
        // The remaining Context methods are not needed for the tests.
        // They are implemented to satisfy the interface contract.
        // -----------------------------------------------------------------
        @Override public Object lookup(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) throws NamingException { bind(name, obj); }
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException { /* no resources to release */ }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void composeName(javax.naming.Name name, javax.naming.Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(Object name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void addToEnvironment(Object name, Object value) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> listBindings(javax.naming.Name name, boolean b) throws NamingException { throw new UnsupportedOperationException(); }
    }

    // -----------------------------------------------------------------
    // 1. Security check – positive path
    // -----------------------------------------------------------------
    @Test
    public void testJndiNameSecurityCheck_validName() throws NamingException {
        String valid = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myResource";
        // Should not throw
        JNDIUtil.jndiNameSecurityCheck(valid);
    }

    // -----------------------------------------------------------------
    // 2. Security check – negative path
    // -----------------------------------------------------------------
    @Test
    public void testJndiNameSecurityCheck_invalidName() {
        String invalid = "ldap://example.com/resource";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalid);
            fail("Expected NamingException for name not starting with the required namespace");
        } catch (NamingException e) {
            String expectedMsg = JNDIUtil.RESTRICTION_MSG + invalid;
            assertEquals(expectedMsg, e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // 3. lookupObject – null context returns null
    // -----------------------------------------------------------------
    @Test
    public void testLookupObject_nullContext() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "any");
        assertNull(result);
    }

    // -----------------------------------------------------------------
    // 4. lookupObject – null or empty name returns null
    // -----------------------------------------------------------------
    @Test
    public void testLookupObject_nullOrEmptyName() throws NamingException {
        SimpleContext ctx = new SimpleContext();

        assertNull(JNDIUtil.lookupObject(ctx, null));
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        assertNull(JNDIUtil.lookupObject(ctx, "   "));
    }

    // -----------------------------------------------------------------
    // 5. lookupObject – successful lookup
    // -----------------------------------------------------------------
    @Test
    public void testLookupObject_successfulLookup() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "myObject";
        String expected = "hello world";

        ctx.bind(name, expected);

        Object actual = JNDIUtil.lookupObject(ctx, name);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    // 6. lookupObject – name not bound -> NamingException propagates
    // -----------------------------------------------------------------
    @Test
    public void testLookupObject_nameNotBound() {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "missing";

        try {
            JNDIUtil.lookupObject(ctx, name);
            fail("Expected NamingException because the name is not bound");
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains("Name not bound"));
        }
    }

    // -----------------------------------------------------------------
    // 7. lookupString – happy path (returns String)
    // -----------------------------------------------------------------
    @Test
    public void testLookupString_happyPath() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "stringValue";
        String expected = "testString";

        ctx.bind(name, expected);

        String actual = JNDIUtil.lookupString(ctx, name);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    // 8. lookupString – underlying object is not a String (ClassCastException)
    // -----------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testLookupString_nonStringObject() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "intValue";

        ctx.bind(name, Integer.valueOf(42));

        // This should throw a ClassCastException when the cast to String is performed
        JNDIUtil.lookupString(ctx, name);
    }

    // -----------------------------------------------------------------
    // 9. getInitialContext() – sanity check that it returns a non‑null Context
    //     (environment‑agnostic; we only assert that no exception is thrown)
    // -----------------------------------------------------------------
    @Test
    public void testGetInitialContext_noProperties() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        ctx.close(); // clean up any resources
    }

    // -----------------------------------------------------------------
    // 10. getInitialContext(Hashtable) – with empty properties
    // -----------------------------------------------------------------
    @Test
    public void testGetInitialContext_withEmptyProperties() throws NamingException {
        Hashtable<Object, Object> props = new Hashtable<>();
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext created with empty Hashtable should not be null", ctx);
        ctx.close();
    }
}
