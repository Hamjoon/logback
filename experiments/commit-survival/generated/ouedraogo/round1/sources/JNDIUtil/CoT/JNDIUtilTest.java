package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.*;
import java.util.Hashtable;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /* ---------------------------------------------------------------------- */
    /* List of public methods in JNDIUtil (extracted from the source)        */
    /* ---------------------------------------------------------------------- */
    // public static Context getInitialContext() throws NamingException
    // public static Context getInitialContext(Hashtable<?, ?> props) throws NamingException
    // public static Object lookupObject(Context ctx, String name) throws NamingException
    // public static void jndiNameSecurityCheck(String name) throws NamingException
    // public static String lookupString(Context ctx, String name) throws NamingException

    /* ---------------------------------------------------------------------- */
    /* Helper: a very small in‑memory Context implementation used for tests   */
    /* ---------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> bindings = new HashMap<>();

        @Override
        public Object lookup(String name) throws NamingException {
            if (bindings.containsKey(name)) {
                return bindings.get(name);
            }
            throw new NameNotFoundException("Name [" + name + "] not bound");
        }

        @Override
        public void bind(String name, Object obj) throws NamingException {
            if (bindings.containsKey(name)) {
                throw new NameAlreadyBoundException("Name [" + name + "] already bound");
            }
            bindings.put(name, obj);
        }

        // The remaining Context methods are not needed for the tests.
        // They are implemented as no‑op or throwing UnsupportedOperationException.

        @Override public void close() throws NamingException {}
        @Override public String getNameInNamespace() throws NamingException { return ""; }
        @Override public void rebind(String name, Object obj) throws NamingException { bindings.put(name, obj); }
        @Override public void unbind(String name) throws NamingException { bindings.remove(name); }
        @Override public void rename(String oldName, String newName) throws NamingException {
            Object obj = bindings.remove(oldName);
            if (obj == null) {
                throw new NameNotFoundException(oldName);
            }
            bindings.put(newName, obj);
        }
        @Override public NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookup(Name name) throws NamingException { return lookup(name.toString()); }
        @Override public void bind(Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void rebind(Name name, Object obj) throws NamingException { rebind(name.toString(), obj); }
        @Override public void unbind(Name name) throws NamingException { unbind(name.toString()); }
        @Override public void rename(Name oldName, Name newName) throws NamingException { rename(oldName.toString(), newName.toString()); }
        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { return null; }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { return null; }
        @Override public Hashtable<?,?> getEnvironment() throws NamingException { return new Hashtable<>(); }
        @Override public String composeName(String name, String prefix) throws NamingException { return prefix + "/" + name; }
        @Override public Name composeName(Name name, Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) throws NamingException { return lookup(name); }
        @Override public Object lookupLink(Name name) throws NamingException { return lookup(name.toString()); }
        @Override public void close() { }
    }

    /* ---------------------------------------------------------------------- */
    /* Basic test cases for each public method                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetInitialContext_NoProperties() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
    }

    @Test
    public void testGetInitialContext_WithProperties() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        props.put("someKey", "someValue");
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext with properties should not be null", ctx);
    }

    @Test
    public void testLookupObject_NullContext_ReturnsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, "java:comp/env/foo");
        assertNull("lookupObject should return null when Context is null", result);
    }

    @Test
    public void testLookupObject_NullOrEmptyName_ReturnsNull() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        ctx.bind("java:comp/env/foo", "value");

        assertNull("null name should return null", JNDIUtil.lookupObject(ctx, null));
        assertNull("empty name should return null", JNDIUtil.lookupObject(ctx, ""));
    }

    @Test
    public void testLookupObject_ValidName_ReturnsBoundObject() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String bound = "boundValue";
        ctx.bind("java:comp/env/testObject", bound);

        Object result = JNDIUtil.lookupObject(ctx, "java:comp/env/testObject");
        assertEquals("lookupObject should return the bound object", bound, result);
    }

    @Test
    public void testLookupObject_InvalidSecurityName_ThrowsNamingException() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        ctx.bind("invalid:name", "oops");

        try {
            JNDIUtil.lookupObject(ctx, "invalid:name");
            fail("Expected NamingException due to security check failure");
        } catch (NamingException e) {
            assertTrue("Exception message must contain restriction text",
                    e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
        }
    }

    @Test
    public void testJndiNameSecurityCheck_ValidName() throws NamingException {
        // Should not throw
        JNDIUtil.jndiNameSecurityCheck("java:comp/env/valid");
    }

    @Test
    public void testJndiNameSecurityCheck_InvalidName_ThrowsNamingException() {
        String invalidName = "bad:name";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for name not starting with " + CoreConstants.JNDI_JAVA_NAMESPACE);
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
            assertTrue(e.getMessage().contains(invalidName));
        }
    }

    @Test
    public void testLookupString_ValidString() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String expected = "myString";
        ctx.bind("java:comp/env/myString", expected);

        String result = JNDIUtil.lookupString(ctx, "java:comp/env/myString");
        assertEquals("lookupString should return the bound string", expected, result);
    }

    @Test
    public void testLookupString_NullContext_ReturnsNull() throws NamingException {
        String result = JNDIUtil.lookupString(null, "java:comp/env/anything");
        assertNull("lookupString should return null when Context is null", result);
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case / exception tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLookupObject_NameWithLeadingSpace_FailsSecurityCheck() {
        SimpleContext ctx = new SimpleContext();
        try {
            JNDIUtil.lookupObject(ctx, " java:comp/env/foo");
            fail("Expected NamingException because name does not start exactly with the required namespace");
        } catch (NamingException e) {
            assertTrue(e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
        }
    }

    @Test
    public void testLookupString_NameNotBound_ThrowsNamingException() {
        SimpleContext ctx = new SimpleContext();
        try {
            JNDIUtil.lookupString(ctx, "java:comp/env/notBound");
            fail("Expected NamingException because the name is not bound in the context");
        } catch (NamingException e) {
            // Expected path – the underlying Context throws NameNotFoundException,
            // which is a subclass of NamingException.
            assertTrue(e instanceof NameNotFoundException);
        }
    }
}
