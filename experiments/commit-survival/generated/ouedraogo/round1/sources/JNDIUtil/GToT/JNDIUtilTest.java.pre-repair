package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /**
     * List of public methods in {@link JNDIUtil}
     *
     * <pre>
     *   public static Context getInitialContext() throws NamingException
     *   public static Context getInitialContext(Hashtable<?, ?> props) throws NamingException
     *   public static Object lookupObject(Context ctx, String name) throws NamingException
     *   public static void jndiNameSecurityCheck(String name) throws NamingException
     *   public static String lookupString(Context ctx, String name) throws NamingException
     * </pre>
     */

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetInitialContext_NoParams() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        ctx.close();
    }

    @Test
    public void testGetInitialContext_WithProperties() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        // No special properties are required – we just want to ensure the overload works.
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext created with properties should not be null", ctx);
        ctx.close();
    }

    @Test
    public void testLookupObject_NullContextReturnsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, "java:comp/env/someName");
        assertNull("lookupObject should return null when context is null", result);
    }

    @Test
    public void testLookupObject_NullOrEmptyNameReturnsNull() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        try {
            assertNull("null name should return null", JNDIUtil.lookupObject(ctx, null));
            assertNull("empty name should return null", JNDIUtil.lookupObject(ctx, ""));
            assertNull("blank name should return null", JNDIUtil.lookupObject(ctx, "   "));
        } finally {
            ctx.close();
        }
    }

    @Test(expected = NamingException.class)
    public void testLookupObject_NameWithoutJavaNamespaceThrows() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        try {
            // This name does not start with the required java: namespace
            JNDIUtil.lookupObject(ctx, "my/bad/name");
        } finally {
            ctx.close();
        }
    }

    @Test
    public void testJndiNameSecurityCheck_ValidNamePasses() throws NamingException {
        // The constant defined in CoreConstants is "java:"
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/valid";
        // Should not throw
        JNDIUtil.jndiNameSecurityCheck(validName);
    }

    @Test
    public void testJndiNameSecurityCheck_InvalidNameThrows() {
        String invalidName = "invalid/name";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for name that does not start with java: namespace");
        } catch (NamingException e) {
            String expectedMessageStart = JNDIUtil.RESTRICTION_MSG;
            assertTrue("Exception message should start with restriction message",
                    e.getMessage().startsWith(expectedMessageStart));
            assertTrue("Exception message should contain the offending name", e.getMessage().contains(invalidName));
        }
    }

    @Test
    public void testLookupString_NullContextReturnsNull() throws NamingException {
        String result = JNDIUtil.lookupString(null, CoreConstants.JNDI_JAVA_NAMESPACE + "some/name");
        assertNull("lookupString should return null when context is null", result);
    }

    @Test
    public void testLookupString_NameWithoutJavaNamespaceThrows() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        try {
            JNDIUtil.lookupString(ctx, "bad/name");
            fail("Expected NamingException because name does not start with java: namespace");
        } catch (NamingException e) {
            // Expected
        } finally {
            ctx.close();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLookupObject_NameNotBoundThrowsNamingException() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        try {
            // Use a well‑formed name that is very unlikely to be bound in a fresh context
            String name = CoreConstants.JNDI_JAVA_NAMESPACE + "nonexistent/Name";
            JNDIUtil.lookupObject(ctx, name);
            fail("Expected NamingException because the name is not bound in the context");
        } catch (NamingException e) {
            // Expected – the underlying InitialContext throws NameNotFoundException,
            // which is a subclass of NamingException.
        } finally {
            ctx.close();
        }
    }

    @Test
    public void testLookupString_CastFailurePropagatesClassCastException() throws Exception {
        // Create a simple in‑memory context by using a Hashtable as the environment.
        // Bind an object that is NOT a String and then call lookupString – a
        // ClassCastException should be thrown.
        Hashtable<String, Object> env = new Hashtable<>();
        // Use the default InitialContext factory; binding works for the "java:" namespace
        // only if the provider supports it. To keep the test deterministic we bind under
        // a sub‑namespace that we create ourselves.
        Context ctx = JNDIUtil.getInitialContext(env);
        try {
            String bindName = CoreConstants.JNDI_JAVA_NAMESPACE + "test/Object";
            // Bind an Integer – not a String
            ctx.bind(bindName, Integer.valueOf(42));

            // lookupString will attempt to cast the Integer to String and should fail
            try {
                JNDIUtil.lookupString(ctx, bindName);
                fail("Expected ClassCastException because bound object is not a String");
            } catch (ClassCastException expected) {
                // success
            }
        } finally {
            // Cleanup
            ctx.close();
        }
    }

    @Test
    public void testLookupString_ValidStringReturned() throws NamingException {
        // This test demonstrates a successful round‑trip when a String is bound.
        // Not all JNDI providers allow binding into the java: namespace, but many
        // default implementations (e.g., the filesystem provider) permit it when
        // we supply a custom environment. For the purpose of this unit test we
        // keep it simple and only execute the test if binding succeeds; otherwise
        // we skip it to avoid false failures on environments without write access.
        Hashtable<String, String> env = new Hashtable<>();
        Context ctx = JNDIUtil.getInitialContext(env);
        try {
            String bindName = CoreConstants.JNDI_JAVA_NAMESPACE + "test/Message";
            String value = "Hello JNDI";

            // Attempt to bind – if the provider does not allow it, we simply return.
            try {
                ctx.bind(bindName, value);
            } catch (Exception e) {
                // Provider does not support binding; skip the rest of the test.
                return;
            }

            String result = JNDIUtil.lookupString(ctx, bindName);
            assertEquals("lookupString should return the bound String value", value, result);
        } finally {
            ctx.close();
        }
    }
}
