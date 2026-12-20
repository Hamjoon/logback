package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;
import java.util.Enumeration;
import java.util.Collections;

import static org.junit.Assert.*;

public class JNDIUtil_getInitialContext_2_SBTest {

    /**
     * Verify that {@link JNDIUtil#getInitialContext(Hashtable)} creates an {@link Context}
     * using the supplied environment properties. The test supplies a custom
     * {@code InitialContextFactory} that returns a simple {@link Context}
     * implementation which records the environment it receives. The test then
     * asserts that the returned context contains the expected properties.
     */
    @Test
    public void testGetInitialContext() throws NamingException {
        // Prepare a Hashtable with a custom InitialContextFactory and an arbitrary property.
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, TestInitialContextFactory.class.getName());
        env.put("myKey", "myValue");

        // Invoke the method under test.
        Context ctx = JNDIUtil.getInitialContext(env);

        // Verify that the returned Context is our SimpleContext and that it received the environment.
        assertTrue("Returned context should be an instance of SimpleContext", ctx instanceof SimpleContext);
        SimpleContext simpleCtx = (SimpleContext) ctx;
        assertEquals("myValue", simpleCtx.getEnvironment().get("myKey"));
    }

    /**
     * A minimal {@link Context} implementation that only stores the environment
     * Hashtable and returns it via {@link #getEnvironment()}. All other methods
     * throw {@link UnsupportedOperationException}.
     */
    public static class SimpleContext implements Context {
        private final Hashtable<?, ?> env;

        public SimpleContext(Hashtable<?, ?> env) {
            // Store a copy to avoid accidental mutation by callers.
            this.env = new Hashtable<>(env);
        }

        @Override
        public Hashtable<?, ?> getEnvironment() throws NamingException {
            return new Hashtable<>(env);
        }

        // ----------------------------------------------------------------------
        // The remaining Context methods are not needed for this test and are
        // therefore stubbed out.
        // ----------------------------------------------------------------------
        @Override public Object lookup(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookup(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void bind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(String name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rebind(javax.naming.Name name, Object obj) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void unbind(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(String oldName, String newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void rename(javax.naming.Name oldName, javax.naming.Name newName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void destroySubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Context createSubcontext(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object addToEnvironment(String propName, Object propVal) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object removeFromEnvironment(String propName) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public void close() throws NamingException { /* no‑op */ }
        @Override public String getNameInNamespace() throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NameParser getNameParser(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(String name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public Object lookupLink(javax.naming.Name name) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(String name, boolean recursive) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<NameClassPair> list(javax.naming.Name name, boolean recursive) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(String name, boolean recursive) throws NamingException { throw new UnsupportedOperationException(); }
        @Override public javax.naming.NamingEnumeration<Binding> listBindings(javax.naming.Name name, boolean recursive) throws NamingException { throw new UnsupportedOperationException(); }
    }

    /**
     * An {@link InitialContextFactory} that returns a {@link SimpleContext}
     * containing the environment it receives.
     */
    public static class TestInitialContextFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleContext(environment);
        }
    }
}
