package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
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

        // All other Context methods are not needed for this test and therefore
        // throw UnsupportedOperationException.
        @Override public Object lookup(String name) { throw new UnsupportedOperationException(); }
        @Override public Object lookup(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) { throw new UnsupportedOperationException(); }
        @Override public void close() { /* no‑op */ }
        @Override public String getNameInNamespace() { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(javax.naming.Name name) { throw new UnsupportedOperationException(); }
        @Override public void composeName(javax.naming.Name name, javax.naming.Name prefix) { throw new UnsupportedOperationException(); }
        @Override public String composeName(String name, String prefix) { throw new UnsupportedOperationException(); }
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
