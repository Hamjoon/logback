package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.naming.Context;
import javax.naming.InitialContextFactory;
import javax.naming.Name;
import javax.naming.NameParser;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.NameClassPair;
import javax.naming.Binding;
import java.util.Hashtable;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 */
public class JNDIUtil_getInitialContext_2_STest {

    /**
     * Minimal {@link Context} implementation that simply stores the environment
     * passed to the {@link InitialContextFactory}.
     */
    private static class TestContext implements Context {
        private final Hashtable<?, ?> env;

        TestContext(Hashtable<?, ?> env) {
            this.env = env;
        }

        @Override
        public Hashtable<?, ?> getEnvironment() throws NamingException {
            return env;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for this test and
        // therefore throw UnsupportedOperationException.  They must still
        // declare the {@code NamingException} that the interface requires.
        // -----------------------------------------------------------------
        @Override public Object lookup(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookup(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(Name name) throws NamingException { throw new UnsupportedOperationException(); }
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
        @Override public Object lookupLink(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public NameParser getNameParser(Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Name composeName(Name name, Name prefix) throws NamingException { return name; }
        @Override public String composeName(String name, String prefix) throws NamingException { return name + prefix; }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException { /* no‑op */ }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
    }

    /**
     * {@link InitialContextFactory} that returns a {@link TestContext} containing the
     * supplied environment.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new TestContext(environment);
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify that a custom InitialContextFactory is honoured.
        // ------------------------------------------------------------
        Hashtable<String, String> props = new Hashtable<>();
        props.put(Context.INITIAL_CONTEXT_FACTORY, TestInitialContextFactory.class.getName());
        props.put("customKey", "customValue");

        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("Context should not be null", ctx);
        assertTrue("Context should be an instance of TestContext", ctx instanceof TestContext);
        assertEquals("customValue", ctx.getEnvironment().get("customKey"));

        // ------------------------------------------------------------
        // 2. Verify that passing null does not throw and returns a non‑null Context.
        // ------------------------------------------------------------
        Context defaultCtx = JNDIUtil.getInitialContext(null);
        assertNotNull("Default context should not be null", defaultCtx);
        // The concrete type of the default context depends on the JNDI implementation;
        // we only assert that we obtained a Context instance without an exception.
    }
}
