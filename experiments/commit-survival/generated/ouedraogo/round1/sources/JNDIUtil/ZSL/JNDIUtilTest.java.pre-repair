package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /**
     * Helper Context implementation that stores bindings in a simple {@link HashMap}.
     * Only the methods required by the tests are implemented; all others throw
     * {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> bindings = new HashMap<>();

        void bind(String name, Object obj) {
            bindings.put(name, obj);
        }

        @Override
        public Object lookup(String name) throws NamingException {
            if (bindings.containsKey(name)) {
                return bindings.get(name);
            }
            throw new NamingException("Name [" + name + "] not found in SimpleContext");
        }

        // ---------------------------------------------------------------------
        // The remaining Context methods are not needed for the current test suite.
        // They are implemented to satisfy the interface contract.
        // ---------------------------------------------------------------------
        @Override public Object lookup(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?, ?> getEnvironment() { throw new UnsupportedOperationException(); }
        @Override public void close() { /* no resources to release */ }
        @Override public String getNameInNamespace() { throw new UnsupportedOperationException(); }
    }

    // -------------------------------------------------------------------------
    // Tests for getInitialContext() and getInitialContext(Hashtable)
    // -------------------------------------------------------------------------

    @Test(expected = NamingException.class)
    public void testGetInitialContextThrowsWhenNoProvider() throws NamingException {
        // In a plain JDK environment without any JNDI provider configured,
        // creating a default InitialContext should fail with NamingException.
        JNDIUtil.getInitialContext();
    }

    @Test(expected = NamingException.class)
    public void testGetInitialContextWithPropertiesThrowsWhenNoProvider() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        // No JNDI factory is supplied – the call must fail.
        JNDIUtil.getInitialContext(props);
    }

    // -------------------------------------------------------------------------
    // Tests for jndiNameSecurityCheck
    // -------------------------------------------------------------------------

    @Test
    public void testJndiNameSecurityCheckAcceptsValidName() throws NamingException {
        String valid = CoreConstants.JNDI_JAVA_NAMESPACE + "valid/name";
        // Should not throw an exception
        JNDIUtil.jndiNameSecurityCheck(valid);
    }

    @Test
    public void testJndiNameSecurityCheckRejectsInvalidName() {
        String invalid = "invalid/name";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalid);
            fail("Expected NamingException for invalid JNDI name");
        } catch (NamingException e) {
            String expectedMsg = JNDIUtil.RESTRICTION_MSG + invalid;
            assertEquals(expectedMsg, e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Tests for lookupObject
    // -------------------------------------------------------------------------

    @Test
    public void testLookupObjectReturnsNullWhenContextIsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "anything");
        assertNull(result);
    }

    @Test
    public void testLookupObjectReturnsNullWhenNameIsNullOrEmpty() throws NamingException {
        SimpleContext ctx = new SimpleContext();

        assertNull(JNDIUtil.lookupObject(ctx, null));
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        assertNull(JNDIUtil.lookupObject(ctx, "   "));
    }

    @Test
    public void testLookupObjectFailsSecurityCheckForBadNamespace() {
        SimpleContext ctx = new SimpleContext();
        String badName = "badNamespace/resource";

        try {
            JNDIUtil.lookupObject(ctx, badName);
            fail("Expected NamingException because name does not start with the required namespace");
        } catch (NamingException e) {
            String expectedMsg = JNDIUtil.RESTRICTION_MSG + badName;
            assertEquals(expectedMsg, e.getMessage());
        }
    }

    @Test
    public void testLookupObjectReturnsBoundObject() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "myObject";
        String expected = "Hello JNDI";

        ctx.bind(name, expected);

        Object result = JNDIUtil.lookupObject(ctx, name);
        assertSame(expected, result);
    }

    @Test
    public void testLookupObjectPropagatesNamingExceptionWhenNameNotBound() {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "missing";

        try {
            JNDIUtil.lookupObject(ctx, name);
            fail("Expected NamingException because the name is not bound in the context");
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains("not found"));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for lookupString
    // -------------------------------------------------------------------------

    @Test
    public void testLookupStringReturnsStringWhenBound() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "myString";
        String expected = "StringValue";

        ctx.bind(name, expected);

        String result = JNDIUtil.lookupString(ctx, name);
        assertEquals(expected, result);
    }

    @Test
    public void testLookupStringThrowsClassCastExceptionWhenObjectIsNotString() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "notAString";
        Integer notString = 42;

        ctx.bind(name, notString);

        try {
            JNDIUtil.lookupString(ctx, name);
            fail("Expected ClassCastException because the bound object is not a String");
        } catch (ClassCastException e) {
            // Expected – the method casts the result to String without checking.
        }
    }

    @Test
    public void testLookupStringReturnsNullWhenContextIsNull() throws NamingException {
        String result = JNDIUtil.lookupString(null, CoreConstants.JNDI_JAVA_NAMESPACE + "any");
        assertNull(result);
    }

    @Test
    public void testLookupStringReturnsNullWhenNameIsInvalid() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String result = JNDIUtil.lookupString(ctx, null);
        assertNull(result);
    }
}
