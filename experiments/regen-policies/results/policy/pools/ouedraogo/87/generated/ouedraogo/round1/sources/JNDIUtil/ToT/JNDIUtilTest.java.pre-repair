package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;
import java.util.Map;
import java.util.HashMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link JNDIUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>creation of an {@link InitialContext} with and without a custom environment</li>
 *   <li>lookup behaviour for null/empty names and null contexts</li>
 *   <li>security check for JNDI names</li>
 *   <li>successful object and string look‑ups</li>
 *   <li>error scenarios such as illegal JNDI names and class‑cast problems</li>
 * </ul>
 *
 * A tiny in‑memory {@link Context} implementation ( {@code SimpleContext} ) and a matching
 * {@link InitialContextFactory} ( {@code SimpleInitialContextFactory} ) are provided inside the test
 * to avoid any external JNDI provider dependencies.
 */
public class JNDIUtilTest {

    /**
     * Simple {@link Context} implementation that stores bindings in a {@link HashMap}.
     * Only the methods required by the tests are implemented; all others throw
     * {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> bindings = new HashMap<>();

        /** Bind an object to a name. */
        @Override
        public void bind(String name, Object obj) throws NamingException {
            if (bindings.containsKey(name)) {
                throw new NamingException("Name already bound: " + name);
            }
            bindings.put(name, obj);
        }

        /** Lookup an object by name. */
        @Override
        public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not found: " + name);
            }
            return bindings.get(name);
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the current tests.
        // They are deliberately left unsupported to keep the implementation
        // minimal and to surface accidental usage.
        // -----------------------------------------------------------------
        @Override public Object lookup(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(String name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.Attributes getAttributes(javax.naming.Name name, String[] attrIds) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, int mod_op, javax.naming.directory.Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(javax.naming.Name name, int mod_op, javax.naming.directory.Attributes attrs) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(String name, javax.naming.directory.ModificationItem[] mods) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void modifyAttributes(javax.naming.Name name, javax.naming.directory.ModificationItem[] mods) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.DirContext getSchema(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.DirContext getSchema(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.DirContext getSchemaClassDefinition(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.directory.DirContext getSchemaClassDefinition(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<javax.naming.Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Hashtable<?, ?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException { /* no resources to free */ }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
    }

    /**
     * {@link InitialContextFactory} that always returns a fresh {@link SimpleContext}.
     * The factory is referenced by its fully qualified class name in the
     * {@code java.naming.factory.initial} property of the environment {@link Hashtable}.
     */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleContext();
        }
    }

    // -----------------------------------------------------------------
    // Helper to build an environment that forces the JNDI subsystem to use
    // our SimpleInitialContextFactory.
    // -----------------------------------------------------------------
    private Hashtable<String, String> buildEnv() {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY,
                SimpleInitialContextFactory.class.getName());
        return env;
    }

    // -----------------------------------------------------------------
    // Tests for getInitialContext()
    // -----------------------------------------------------------------

    @Test
    public void getInitialContext_withoutProperties_returnsContext() throws Exception {
        // When no JNDI provider is configured the default InitialContext may throw,
        // but the contract of JNDIUtil is simply to delegate to new InitialContext().
        // The test asserts that the call does not unexpectedly return null.
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        // The returned context is expected to be closeable without error.
        ctx.close();
    }

    @Test
    public void getInitialContext_withCustomFactory_returnsSimpleContext() throws Exception {
        Hashtable<String, String> env = buildEnv();
        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("Context returned by custom factory must not be null", ctx);
        assertTrue("Returned context should be an instance of SimpleContext",
                ctx instanceof SimpleContext);
        ctx.close();
    }

    // -----------------------------------------------------------------
    // Tests for lookupObject()
    // -----------------------------------------------------------------

    @Test
    public void lookupObject_nullContext_returnsNull() throws Exception {
        Object result = JNDIUtil.lookupObject(null, "java:comp/env/foo");
        assertNull("Lookup with null context must return null", result);
    }

    @Test
    public void lookupObject_nullOrEmptyName_returnsNull() throws Exception {
        Context ctx = new SimpleContext();
        // null name
        assertNull(JNDIUtil.lookupObject(ctx, null));
        // empty string
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        // string consisting only of spaces
        assertNull(JNDIUtil.lookupObject(ctx, "    "));
    }

    @Test
    public void lookupObject_nameFailsSecurityCheck_throwsNamingException() throws Exception {
        Context ctx = new SimpleContext();
        String illegalName = "invalid:namespace/name";
        try {
            JNDIUtil.lookupObject(ctx, illegalName);
            fail("Expected NamingException because name does not start with " + CoreConstants.JNDI_JAVA_NAMESPACE);
        } catch (NamingException e) {
            assertThat(e.getMessage(), containsString(JNDIUtil.RESTRICTION_MSG));
        }
    }

    @Test
    public void lookupObject_successfulLookup_returnsBoundObject() throws Exception {
        Context ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "myApp/resource";
        String expected = "myValue";
        ((SimpleContext) ctx).bind(name, expected);

        Object result = JNDIUtil.lookupObject(ctx, name);
        assertEquals("Returned object must match the bound value", expected, result);
    }

    // -----------------------------------------------------------------
    // Tests for jndiNameSecurityCheck()
    // -----------------------------------------------------------------

    @Test
    public void jndiNameSecurityCheck_validName_passesSilently() throws Exception {
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "valid/name";
        // Should not throw
        JNDIUtil.jndiNameSecurityCheck(validName);
    }

    @Test
    public void jndiNameSecurityCheck_invalidName_throwsNamingException() throws Exception {
        String invalidName = "java:comp/invalid";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for an invalid JNDI name");
        } catch (NamingException e) {
            assertEquals(JNDIUtil.RESTRICTION_MSG + invalidName, e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // Tests for lookupString()
    // -----------------------------------------------------------------

    @Test
    public void lookupString_successfulStringLookup() throws Exception {
        Context ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "string/value";
        String expected = "hello world";
        ((SimpleContext) ctx).bind(name, expected);

        String result = JNDIUtil.lookupString(ctx, name);
        assertEquals("lookupString must return the exact string bound in context", expected, result);
    }

    @Test
    public void lookupString_nonStringObject_throwsClassCastException() throws Exception {
        Context ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "nonString/object";
        Integer notAString = 42;
        ((SimpleContext) ctx).bind(name, notAString);

        try {
            JNDIUtil.lookupString(ctx, name);
            fail("Expected ClassCastException when the bound object is not a String");
        } catch (ClassCastException e) {
            // Expected path – nothing to assert further.
        }
    }

    @Test
    public void lookupString_nullContext_returnsNull() throws Exception {
        String result = JNDIUtil.lookupString(null, CoreConstants.JNDI_JAVA_NAMESPACE + "anything");
        assertNull("lookupString with null context must return null", result);
    }

    @Test
    public void lookupString_nullOrEmptyName_returnsNull() throws Exception {
        Context ctx = new SimpleContext();
        assertNull(JNDIUtil.lookupString(ctx, null));
        assertNull(JNDIUtil.lookupString(ctx, ""));
        assertNull(JNDIUtil.lookupString(ctx, "   "));
    }
}
