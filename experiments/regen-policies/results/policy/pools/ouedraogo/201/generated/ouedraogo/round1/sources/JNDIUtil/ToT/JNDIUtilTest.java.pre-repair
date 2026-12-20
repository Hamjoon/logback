package ch.qos.logback.core.util;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link JNDIUtil}.
 *
 * The tests are written from the perspective of three independent experts.
 * Each expert contributes one test per public method, covering typical,
 * edge‑case and error scenarios.  The suite verifies:
 *
 * <ul>
 *   <li>Successful creation of an {@link InitialContext} (with and without properties).</li>
 *   <li>Correct handling of {@code null} and empty inputs in {@code lookupObject}.</li>
 *   <li>Security check enforcement for JNDI names.</li>
 *   <li>Proper lookup and casting behaviour of {@code lookupString}.</li>
 *   <li>Exception messages and types.</li>
 * </ul>
 *
 * No external libraries beyond JUnit, Hamcrest and Mockito (used only for
 * a lightweight {@link Context} mock) are employed, and all objects are
 * instantiated via the constructors or factory methods shown in the source
 * code of {@link JNDIUtil}.
 */
public class JNDIUtilTest {

    // -----------------------------------------------------------------------
    // Helper: a simple in‑memory Context implementation used when we prefer a
    // real object over a Mockito mock.  Only the methods required for the
    // tests are implemented; the rest throw {@link UnsupportedOperationException}.
    // -----------------------------------------------------------------------
    private static class SimpleContext implements Context {
        private final Map<String, Object> bindings = new HashMap<>();

        void bind(String name, Object obj) {
            bindings.put(name, obj);
        }

        // ----------- Context methods needed for the tests -----------------
        @Override
        public Object lookup(String name) throws NamingException {
            if (!bindings.containsKey(name)) {
                throw new NamingException("Name not bound: " + name);
            }
            return bindings.get(name);
        }

        // The remaining Context methods are not needed for the current test
        // suite and therefore are left unimplemented.
        @Override public Object lookup(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context createSubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context createSubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context getEnvironment() { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.naming.Context getDefault() { throw new UnsupportedOperationException(); }
        @Override public java.util.Hashtable<?,?> getEnvironment(java.util.Hashtable<?,?> env) { throw new UnsupportedOperationException(); }
        @Override public java.util.Hashtable<?,?> getEnvironment() { throw new UnsupportedOperationException(); }
        @Override public void close() { /* no-op */ }
        @Override public String getNameInNamespace() { throw new UnsupportedOperationException(); }
    }

    // -----------------------------------------------------------------------
    // Rule to capture expected exceptions together with their messages.
    // -----------------------------------------------------------------------
    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // -----------------------------------------------------------------------
    // 1. Tests for getInitialContext() – Expert A
    // -----------------------------------------------------------------------
    @Test
    public void shouldCreateDefaultInitialContext() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        // The concrete class is InitialContext (implementation‑specific, but we
        // know the default constructor returns that class).
        assertThat(ctx, instanceOf(InitialContext.class));
    }

    @Test
    public void shouldCreateInitialContextWithProperties() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        // Using a dummy property that does not interfere with the default provider.
        props.put("java.naming.factory.initial", "com.sun.jndi.fscontext.RefFSContextFactory");
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext with properties should not be null", ctx);
        assertThat(ctx, instanceOf(InitialContext.class));
    }

    // -----------------------------------------------------------------------
    // 2. Tests for lookupObject() – Expert B
    // -----------------------------------------------------------------------
    @Test
    public void lookupObjectReturnsNullWhenContextIsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, "java:comp/env/myObj");
        assertNull("Result must be null when context is null", result);
    }

    @Test
    public void lookupObjectReturnsNullWhenNameIsNullOrEmpty() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        ctx.bind("java:comp/env/myObj", "value");

        assertNull(JNDIUtil.lookupObject(ctx, null));
        assertNull(JNDIUtil.lookupObject(ctx, ""));
        assertNull(JNDIUtil.lookupObject(ctx, "   "));
    }

    @Test
    public void lookupObjectThrowsWhenNameViolatesSecurity() throws NamingException {
        SimpleContext ctx = new SimpleContext();

        thrown.expect(NamingException.class);
        thrown.expectMessage(JNDIUtil.RESTRICTION_MSG + "invalid/name");
        JNDIUtil.lookupObject(ctx, "invalid/name");
    }

    @Test
    public void lookupObjectDelegatesToContextLookup() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String jndiName = "java:comp/env/myString";
        String expected = "hello world";
        ctx.bind(jndiName, expected);

        Object result = JNDIUtil.lookupObject(ctx, jndiName);
        assertEquals("lookupObject should return the bound value", expected, result);
    }

    // -----------------------------------------------------------------------
    // 3. Tests for jndiNameSecurityCheck() – Expert C
    // -----------------------------------------------------------------------
    @Test
    public void securityCheckAcceptsValidJavaNamespace() throws NamingException {
        // No exception should be thrown for a correct prefix.
        JNDIUtil.jndiNameSecurityCheck("java:comp/env/valid");
    }

    @Test
    public void securityCheckRejectsInvalidPrefix() throws NamingException {
        String badName = "ldap://example.com";
        thrown.expect(NamingException.class);
        thrown.expectMessage(JNDIUtil.RESTRICTION_MSG + badName);
        JNDIUtil.jndiNameSecurityCheck(badName);
    }

    // -----------------------------------------------------------------------
    // 4. Tests for lookupString() – Expert A (again)
    // -----------------------------------------------------------------------
    @Test
    public void lookupStringReturnsStringWhenBoundObjectIsString() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String jndiName = "java:comp/env/stringValue";
        String value = "testString";
        ctx.bind(jndiName, value);

        String result = JNDIUtil.lookupString(ctx, jndiName);
        assertEquals("lookupString should return the bound String", value, result);
    }

    @Test
    public void lookupStringPropagatesClassCastExceptionForNonString() throws NamingException {
        SimpleContext ctx = new SimpleContext();
        String jndiName = "java:comp/env/number";
        Integer number = 42;
        ctx.bind(jndiName, number);

        thrown.expect(ClassCastException.class);
        JNDIUtil.lookupString(ctx, jndiName);
    }

    @Test
    public void lookupStringHandlesNullContextGracefully() throws NamingException {
        // According to lookupObject contract, null context yields null.
        assertNull(JNDIUtil.lookupString(null, "java:comp/env/anything"));
    }

    @Test
    public void lookupStringHandlesInvalidNameThroughSecurityCheck() throws NamingException {
        SimpleContext ctx = new SimpleContext();

        thrown.expect(NamingException.class);
        thrown.expectMessage(startsWith(JNDIUtil.RESTRICTION_MSG));
        JNDIUtil.lookupString(ctx, "bad/name");
    }
}
