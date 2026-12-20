package ch.qos.logback.core.util;

// Required imports
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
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
 * Comprehensive JUnit4 test suite for {@link JNDIUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Creation of an {@link InitialContext} using a custom {@link InitialContextFactory}.</li>
 *   <li>Security checks for JNDI names.</li>
 *   <li>Lookup of objects and strings with various edge‑cases (nulls, empty strings, invalid prefixes).</li>
 *   <li>Behaviour of {@code lookupString} when the underlying object is not a {@code String}.</li>
 * </ul>
 *
 * No external libraries are mocked; a tiny in‑memory {@link Context}
 * implementation ( {@code SimpleContext}) is used to provide deterministic JNDI behaviour.
 */
public class JNDIUtilTest {

    /**
     * Simple in‑memory {@link Context} implementation that stores bindings in a {@link Map}.
     * Only the methods required for the tests are implemented; the rest throw
     * {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> bindings = new HashMap<>();

        // -----------------------------------------------------------------
        // Methods required for the test suite
        // -----------------------------------------------------------------
        @Override
        public Object lookup(String name) throws NamingException {
            if (bindings.containsKey(name)) {
                return bindings.get(name);
            }
            throw new NamingException("Name not bound: " + name);
        }

        @Override
        public void bind(String name, Object obj) throws NamingException {
            bindings.put(name, obj);
        }

        // -----------------------------------------------------------------
        // The rest of the Context API – not needed for the tests.
        // -----------------------------------------------------------------
        @Override public void close() throws NamingException { }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public java.util.Hashtable<?,?> getEnvironment() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public java.util.NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public java.util.NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookup(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(Name oldName, Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<NameClassPair> list(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NamingEnumeration<Binding> listBindings(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.Name composeName(Name name, Name prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public String composeName(String name, String prefix) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(Name propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(Name propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close(Name name) throws NamingException { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link InitialContextFactory} that always returns a fresh {@link SimpleContext}.
     */
    public static class SimpleInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) {
            return new SimpleContext();
        }
    }

    // -----------------------------------------------------------------
    // Tests for getInitialContext(Hashtable)
    // -----------------------------------------------------------------
    @Test
    public void testGetInitialContext_WithCustomFactory_ReturnsSimpleContext() throws Exception {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, SimpleInitialContextFactory.class.getName());

        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("Context should not be null", ctx);
        assertTrue("Context should be an instance of SimpleContext", ctx instanceof SimpleContext);
    }

    // -----------------------------------------------------------------
    // Tests for jndiNameSecurityCheck
    // -----------------------------------------------------------------
    @Test
    public void testJndiNameSecurityCheck_ValidName_Passes() throws Exception {
        String valid = CoreConstants.JNDI_JAVA_NAMESPACE + "my/resource";
        // should not throw
        JNDIUtil.jndiNameSecurityCheck(valid);
    }

    @Test
    public void testJndiNameSecurityCheck_InvalidName_ThrowsNamingException() {
        String invalid = "java:comp/env/invalid";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalid);
            fail("Expected NamingException for name not starting with the required namespace");
        } catch (NamingException e) {
            assertThat(e.getMessage(), containsString(JNDIUtil.RESTRICTION_MSG));
            assertThat(e.getMessage(), containsString(invalid));
        }
    }

    // -----------------------------------------------------------------
    // Tests for lookupObject
    // -----------------------------------------------------------------
    @Test
    public void testLookupObject_NullContext_ReturnsNull() throws Exception {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "something");
        assertNull(result);
    }

    @Test
    public void testLookupObject_NullOrEmptyName_ReturnsNull() throws Exception {
        SimpleContext ctx = new SimpleContext();

        assertNull(JNDIUtil.lookupObject(ctx, null));
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        assertNull(JNDIUtil.lookupObject(ctx, "   ")); // whitespace considered non‑null but not empty – still passes the security check, so we expect a NamingException
    }

    @Test
    public void testLookupObject_InvalidPrefix_ThrowsNamingException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        String badName = "invalid/name";

        try {
            JNDIUtil.lookupObject(ctx, badName);
            fail("Expected NamingException due to invalid prefix");
        } catch (NamingException e) {
            assertThat(e.getMessage(), containsString(JNDIUtil.RESTRICTION_MSG));
        }
    }

    @Test
    public void testLookupObject_ValidName_ReturnsBoundObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "myObject";
        String expected = "hello";

        ctx.bind(name, expected);
        Object actual = JNDIUtil.lookupObject(ctx, name);
        assertEquals(expected, actual);
    }

    @Test
    public void testLookupObject_NameNotBound_PropagatesNamingException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "missing";

        try {
            JNDIUtil.lookupObject(ctx, name);
            fail("Expected NamingException because the name is not bound");
        } catch (NamingException e) {
            assertThat(e.getMessage(), containsString("Name not bound"));
        }
    }

    // -----------------------------------------------------------------
    // Tests for lookupString
    // -----------------------------------------------------------------
    @Test
    public void testLookupString_ValidStringBinding_ReturnsString() throws Exception {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "stringValue";
        String value = "testString";

        ctx.bind(name, value);
        String result = JNDIUtil.lookupString(ctx, name);
        assertEquals(value, result);
    }

    @Test
    public void testLookupString_BoundNonStringObject_ThrowsClassCastException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "integerValue";
        Integer value = 42;

        ctx.bind(name, value);
        try {
            JNDIUtil.lookupString(ctx, name);
            fail("Expected ClassCastException because the bound object is not a String");
        } catch (ClassCastException e) {
            // Expected path
        }
    }

    @Test
    public void testLookupString_NullContext_ReturnsNull() throws Exception {
        String result = JNDIUtil.lookupString(null, CoreConstants.JNDI_JAVA_NAMESPACE + "anything");
        assertNull(result);
    }

    @Test
    public void testLookupString_NullName_ReturnsNull() throws Exception {
        SimpleContext ctx = new SimpleContext();
        assertNull(JNDIUtil.lookupString(ctx, null));
    }

    // -----------------------------------------------------------------
    // Tests for getInitialContext() without parameters (best‑effort)
    // -----------------------------------------------------------------
    @Test(expected = NamingException.class)
    public void testGetInitialContext_DefaultEnvironment_ThrowsNamingException() throws Exception {
        // In a plain JVM without a JNDI provider, the default constructor is expected to fail.
        // The test asserts that the method propagates the NamingException.
        JNDIUtil.getInitialContext();
    }
}
