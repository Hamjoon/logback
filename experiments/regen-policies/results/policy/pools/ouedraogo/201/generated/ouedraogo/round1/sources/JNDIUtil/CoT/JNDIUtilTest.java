package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.*;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /**
     * A very small in‑memory implementation of {@link Context} that supports only the
     * operations needed for the tests (bind, lookup and close). All other methods
     * throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> bindings = new ConcurrentHashMap<>();

        @Override
        public Object lookup(String name) throws NamingException {
            if (bindings.containsKey(name)) {
                return bindings.get(name);
            }
            throw new NameNotFoundException("Name not bound: " + name);
        }

        @Override
        public void bind(String name, Object obj) throws NamingException {
            if (bindings.containsKey(name)) {
                throw new NameAlreadyBoundException("Name already bound: " + name);
            }
            bindings.put(name, obj);
        }

        // --------------------------------------------------------------------
        // The remaining Context methods are not required for the current test
        // suite. They are implemented to satisfy the interface contract.
        // --------------------------------------------------------------------
        @Override public Object lookup(Name name) throws NamingException { return lookup(name.toString()); }
        @Override public void bind(Name name, Object obj) throws NamingException { bind(name.toString(), obj); }
        @Override public void rebind(String name, Object obj) throws NamingException { bindings.put(name, obj); }
        @Override public void rebind(Name name, Object obj) throws NamingException { rebind(name.toString(), obj); }
        @Override public void unbind(String name) throws NamingException { bindings.remove(name); }
        @Override public void unbind(Name name) throws NamingException { unbind(name.toString()); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(Name oldName, Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?,?> getEnvironment() throws NamingException { return new Hashtable<>(); }
        @Override public void close() throws NamingException { /* no resources to free */ }
        @Override public String getNameInNamespace() throws NamingException { return ""; }
        @Override public Object lookupLink(String name) throws NamingException { return lookup(name); }
        @Override public Object lookupLink(Name name) throws NamingException { return lookup(name); }
        @Override public NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void composeName(Name name, Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
    }

    /**
     * Factory required by {@link InitialContext} when a custom environment is
     * supplied. It simply returns a new {@link SimpleContext}.
     */
    public static class SimpleContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleContext();
        }
    }

    // --------------------------------------------------------------------
    // 1.  Public method signatures (extracted for reference)
    // --------------------------------------------------------------------
    // public static Context getInitialContext() throws NamingException
    // public static Context getInitialContext(Hashtable<?, ?> props) throws NamingException
    // public static Object lookupObject(Context ctx, String name) throws NamingException
    // public static void jndiNameSecurityCheck(String name) throws NamingException
    // public static String lookupString(Context ctx, String name) throws NamingException

    // --------------------------------------------------------------------
    // Basic functionality tests
    // --------------------------------------------------------------------
    @Test
    public void testGetInitialContext_withoutProperties_returnsNonNullContext() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("Initial context should not be null", ctx);
    }

    @Test
    public void testGetInitialContext_withProperties_returnsSimpleContext() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        // Tell JNDI to use our SimpleContextFactory
        env.put(Context.INITIAL_CONTEXT_FACTORY,
                SimpleContextFactory.class.getName());

        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("Context returned with custom factory should not be null", ctx);
        assertTrue("Returned context should be an instance of SimpleContext",
                ctx instanceof SimpleContext);
    }

    @Test
    public void testLookupObject_successfulLookup() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myObject";
        String expected = "hello world";

        ctx.bind(name, expected);
        Object result = JNDIUtil.lookupObject(ctx, name);
        assertEquals("lookupObject should return the bound object", expected, result);
    }

    @Test
    public void testLookupObject_nullContext_returnsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "anything");
        assertNull("lookupObject should return null when context is null", result);
    }

    @Test
    public void testLookupObject_nullOrEmptyName_returnsNull() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        // bind a valid entry – it will never be looked up because the name is invalid
        ctx.bind(CoreConstants.JNDI_JAVA_NAMESPACE + "valid/name", "value");

        assertNull("null name should return null", JNDIUtil.lookupObject(ctx, null));
        assertNull("empty string name should return null", JNDIUtil.lookupObject(ctx, ""));
        assertNull("string with only spaces should return null", JNDIUtil.lookupObject(ctx, "   "));
    }

    @Test(expected = NamingException.class)
    public void testLookupObject_nameViolatesSecurity_throwsNamingException() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String illegalName = "invalid/name";
        ctx.bind(illegalName, "value");
        // This call must trigger the security check and throw NamingException
        JNDIUtil.lookupObject(ctx, illegalName);
    }

    @Test
    public void testJndiNameSecurityCheck_validName_passes() throws NamingException {
        String valid = CoreConstants.JNDI_JAVA_NAMESPACE + "some/name";
        // No exception expected
        JNDIUtil.jndiNameSecurityCheck(valid);
    }

    @Test
    public void testJndiNameSecurityCheck_invalidName_throwsNamingException() {
        String invalid = "bad/name";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalid);
            fail("Expected NamingException for name not starting with the required namespace");
        } catch (NamingException e) {
            assertTrue("Exception message should contain the restriction message",
                    e.getMessage().contains(JNDIUtil.RESTRICTION_MSG));
            assertTrue("Exception message should contain the offending name",
                    e.getMessage().contains(invalid));
        }
    }

    @Test
    public void testLookupString_successfulLookup() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/stringValue";
        String expected = "string result";

        ctx.bind(name, expected);
        String result = JNDIUtil.lookupString(ctx, name);
        assertEquals("lookupString should return the bound string", expected, result);
    }

    @Test(expected = ClassCastException.class)
    public void testLookupString_nonStringObject_throwsClassCastException() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/objectValue";
        Integer nonString = 42;

        ctx.bind(name, nonString);
        // The cast inside lookupString will fail
        JNDIUtil.lookupString(ctx, name);
    }

    // --------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // --------------------------------------------------------------------
    @Test
    public void testLookupObject_nameNotBound_throwsNameNotFoundException() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "does/not/exist";

        try {
            JNDIUtil.lookupObject(ctx, name);
            fail("Expected NameNotFoundException for a name that has not been bound");
        } catch (NameNotFoundException e) {
            // expected
        }
    }

    @Test
    public void testGetInitialContext_withInvalidFactory_throwsNamingException() {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "non.existent.Factory");

        try {
            JNDIUtil.getInitialContext(env);
            fail("Expected NamingException because the factory class cannot be loaded");
        } catch (NamingException e) {
            // expected
        }
    }
}
