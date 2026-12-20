package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;

public class JNDIUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for getInitialContext()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void getInitialContext_shouldReturnNonNullContext() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext must not be null", ctx);
        // The returned object must implement javax.naming.Context
        assertTrue("Returned object must be a Context", ctx instanceof Context);
    }

    @Test
    public void getInitialContext_withProperties_shouldReturnNonNullContext() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        // No special properties are required – an empty Hashtable is legal.
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext with properties must not be null", ctx);
        assertTrue("Returned object must be a Context", ctx instanceof Context);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for jndiNameSecurityCheck(String)                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void jndiNameSecurityCheck_validName_shouldNotThrow() throws NamingException {
        // a name that starts with the required namespace is accepted
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myObj";
        // should complete without exception
        JNDIUtil.jndiNameSecurityCheck(validName);
    }

    @Test
    public void jndiNameSecurityCheck_invalidName_shouldThrowNamingException() {
        String invalidName = "invalid:name";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for name not starting with the JNDI namespace");
        } catch (NamingException e) {
            String expectedMessage = JNDIUtil.RESTRICTION_MSG + invalidName;
            assertEquals("Exception message must match the restriction message", expectedMessage, e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for lookupObject(Context, String)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void lookupObject_nullContext_returnsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "some/name");
        assertNull("lookupObject must return null when the Context argument is null", result);
    }

    @Test
    public void lookupObject_nullOrEmptyName_returnsNull() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();

        // null name
        assertNull("null name should yield null", JNDIUtil.lookupObject(ctx, null));

        // empty string
        assertNull("empty name should yield null", JNDIUtil.lookupObject(ctx, ""));

        // string consisting only of spaces
        assertNull("all‑space name should yield null", JNDIUtil.lookupObject(ctx, "   "));
    }

    @Test
    public void lookupObject_nameNotInContext_throwsNamingException() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "nonexistent/object";

        try {
            JNDIUtil.lookupObject(ctx, name);
            fail("Expected NamingException because the name is not bound in the context");
        } catch (NamingException e) {
            // Expected path – the exact subclass (e.g., NameNotFoundException) is not important.
            assertTrue("Exception message should contain the looked‑up name",
                    e.getMessage().contains(name));
        }
    }

    @Test
    public void lookupObject_invalidNamespace_throwsNamingException() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        String invalidName = "bad:namespace/object";

        try {
            JNDIUtil.lookupObject(ctx, invalidName);
            fail("Expected NamingException because the name does not start with the required JNDI namespace");
        } catch (NamingException e) {
            String expectedMessage = JNDIUtil.RESTRICTION_MSG + invalidName;
            assertEquals("Exception message must reflect the security check", expectedMessage, e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for lookupString(Context, String)                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void lookupString_nullContext_returnsNull() throws NamingException {
        String result = JNDIUtil.lookupString(null, CoreConstants.JNDI_JAVA_NAMESPACE + "any/name");
        assertNull("lookupString must return null when the Context argument is null", result);
    }

    @Test
    public void lookupString_nullOrEmptyName_returnsNull() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();

        assertNull("null name should yield null", JNDIUtil.lookupString(ctx, null));
        assertNull("empty name should yield null", JNDIUtil.lookupString(ctx, ""));
        assertNull("all‑space name should yield null", JNDIUtil.lookupString(ctx, "   "));
    }

    @Test
    public void lookupString_nonStringObject_throwsClassCastException() throws NamingException {
        // Bind a non‑String object (an Integer) under a valid JNDI name.
        Context ctx = JNDIUtil.getInitialContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "test/integer";

        // The default InitialContext in a plain JVM is writable for the "java:" namespace.
        // If the bind fails (e.g., due to a read‑only context), the test is aborted with a clear message.
        try {
            ctx.bind(name, Integer.valueOf(42));
        } catch (NamingException bindEx) {
            // If binding is not possible in the execution environment, skip this part of the test.
            // This situation can happen on restricted containers; the rest of the test suite remains valid.
            System.err.println("Skipping non‑String binding test because the context is read‑only: " + bindEx);
            return;
        }

        try {
            JNDIUtil.lookupString(ctx, name);
            fail("Expected ClassCastException because the bound object is not a String");
        } catch (ClassCastException e) {
            // Expected – the method casts the result to String without checking.
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity test: round‑trip bind & lookup with a String    */
    /* --------------------------------------------------------------------- */

    @Test
    public void lookupString_validStringBinding_returnsValue() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "test/string";
        String expected = "hello‑world";

        try {
            ctx.bind(name, expected);
        } catch (NamingException bindEx) {
            // If the environment does not allow binding, we simply skip this test.
            System.err.println("Skipping bind‑and‑lookup test because the context is read‑only: " + bindEx);
            return;
        }

        String actual = JNDIUtil.lookupString(ctx, name);
        assertEquals("lookupString must return the exact String that was bound", expected, actual);
    }
}
