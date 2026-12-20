package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 *
 * The original test failed because it referenced a non‑existent
 * {@code com.example.MockFactory}.  This version provides a minimal
 * {@link InitialContextFactory} implementation ( {@link MockFactory} )
 * that simply returns a stub {@link Context} holding the supplied
 * environment.  The test now uses the fully‑qualified name of this
 * inner class, guaranteeing that the factory can be instantiated.
 */
public class JNDIUtil_getInitialContext_2_SBTest {

    /**
     * A very small {@link Context} implementation that only stores the
     * environment map and supports {@link #getEnvironment()} and {@link #close()}.
     * All other methods throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        private final Hashtable<?, ?> env;

        SimpleContext(Hashtable<?, ?> env) {
            // keep a copy to avoid accidental modifications from the caller
            this.env = new Hashtable<>(env);
        }

        @Override
        public Hashtable<?, ?> getEnvironment() {
            return env;
        }

        @Override
        public void close() {
            // nothing to release
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for this test.
        // They are deliberately left unsupported to keep the stub minimal.
        // -----------------------------------------------------------------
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
        @Override public String getNameInNamespace() { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(String name) { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link InitialContextFactory} that returns a {@link SimpleContext}
     * containing the supplied environment.
     */
    public static class MockFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleContext(environment);
        }
    }

    @Test
    public void testGetInitialContext() throws NamingException {
        // -------------------------------------------------
        // 1. Verify that a non‑null Hashtable is passed through
        //    to the created InitialContext and can be retrieved
        //    via Context#getEnvironment().
        // -------------------------------------------------
        Hashtable<String, String> env = new Hashtable<>();
        // Use the real factory class we just defined
        env.put(Context.INITIAL_CONTEXT_FACTORY, MockFactory.class.getName());
        env.put("customKey", "customValue");

        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("Context should not be null", ctx);

        Hashtable<?, ?> returnedEnv = ctx.getEnvironment();
        assertEquals("Factory should be preserved",
                MockFactory.class.getName(), returnedEnv.get(Context.INITIAL_CONTEXT_FACTORY));
        assertEquals("Custom key/value should be preserved",
                "customValue", returnedEnv.get("customKey"));

        // -------------------------------------------------
        // 2. Verify that passing a null Hashtable does not
        //    throw and still returns a valid Context.
        // -------------------------------------------------
        Context ctxNull = JNDIUtil.getInitialContext(null);
        assertNotNull("Context returned for null props should not be null", ctxNull);
        // The default environment should not contain the custom key we used above.
        assertNull("Default environment must not contain customKey",
                ctxNull.getEnvironment().get("customKey"));

        // Clean up resources
        ctx.close();
        ctxNull.close();
    }
}
