package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class JNDIUtilTest {

    /*** ----------------------------------------------------------------------
     *  1.  PUBLIC METHODS OF JNDIUtil (extracted from the source)
     *  ---------------------------------------------------------------------- ***/
    // public static Context getInitialContext() throws NamingException
    // public static Context getInitialContext(Hashtable<?, ?> props) throws NamingException
    // public static Object lookupObject(Context ctx, String name) throws NamingException
    // public static void jndiNameSecurityCheck(String name) throws NamingException
    // public static String lookupString(Context ctx, String name) throws NamingException

    /*** ----------------------------------------------------------------------
     *  2.  BASIC FUNCTIONAL TESTS
     *  ---------------------------------------------------------------------- ***/

    @Test
    public void testGetInitialContextReturnsNonNull() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
    }

    @Test
    public void testGetInitialContextWithPropertiesReturnsNonNull() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        // no special properties are required for the default InitialContext
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext with properties should not be null", ctx);
    }

    @Test
    public void testLookupObjectWithNullContextReturnsNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, "java:comp/env/foo");
        assertNull("Lookup with null context must return null", result);
    }

    @Test
    public void testLookupObjectWithNullOrEmptyNameReturnsNull() throws NamingException {
        Context mockCtx = mock(Context.class);
        assertNull("Lookup with null name must return null",
                JNDIUtil.lookupObject(mockCtx, null));
        assertNull("Lookup with empty string must return null",
                JNDIUtil.lookupObject(mockCtx, ""));
        assertNull("Lookup with all‑space string must return null",
                JNDIUtil.lookupObject(mockCtx, "   "));
    }

    @Test
    public void testLookupObjectValidLookup() throws NamingException {
        Context mockCtx = mock(Context.class);
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myObj";
        Object expected = new Object();

        when(mockCtx.lookup(validName)).thenReturn(expected);

        Object actual = JNDIUtil.lookupObject(mockCtx, validName);
        assertSame("Returned object should be the one supplied by Context.lookup()", expected, actual);
        verify(mockCtx).lookup(validName);
    }

    @Test
    public void testLookupStringValid() throws NamingException {
        Context mockCtx = mock(Context.class);
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/myString";
        String expected = "hello";

        when(mockCtx.lookup(validName)).thenReturn(expected);

        String actual = JNDIUtil.lookupString(mockCtx, validName);
        assertEquals("lookupString should return the string value from the context", expected, actual);
    }

    /*** ----------------------------------------------------------------------
     *  3.  EDGE‑CASE & EXCEPTION TESTS
     *  ---------------------------------------------------------------------- ***/

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void testJndiNameSecurityCheckValidName() throws NamingException {
        // name that exactly starts with the required namespace
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "test";
        // should not throw
        JNDIUtil.jndiNameSecurityCheck(name);
    }

    @Test
    public void testJndiNameSecurityCheckInvalidNameThrows() throws NamingException {
        String invalidName = "invalid/name";

        thrown.expect(NamingException.class);
        thrown.expectMessage(startsWith(JNDIUtil.RESTRICTION_MSG));

        JNDIUtil.jndiNameSecurityCheck(invalidName);
    }

    @Test
    public void testLookupObjectSecurityCheckFailure() throws NamingException {
        Context mockCtx = mock(Context.class);
        String badName = "bad/name";

        thrown.expect(NamingException.class);
        thrown.expectMessage(startsWith(JNDIUtil.RESTRICTION_MSG));

        JNDIUtil.lookupObject(mockCtx, badName);
    }

    @Test
    public void testLookupObjectContextLookupThrowsNamingException() throws NamingException {
        Context mockCtx = mock(Context.class);
        String goodName = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/failing";

        when(mockCtx.lookup(goodName)).thenThrow(new NamingException("forced failure"));

        thrown.expect(NamingException.class);
        thrown.expectMessage("forced failure");

        JNDIUtil.lookupObject(mockCtx, goodName);
    }

    @Test
    public void testLookupStringClassCastException() throws NamingException {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/notAString";
        Integer notAString = 123;

        when(mockCtx.lookup(name)).thenReturn(notAString);

        thrown.expect(ClassCastException.class);
        JNDIUtil.lookupString(mockCtx, name);
    }

    @Test
    public void testLookupObjectNameExactlyNamespace() throws NamingException {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE; // e.g. "java:"

        Object expected = "rootObject";
        when(mockCtx.lookup(name)).thenReturn(expected);

        Object actual = JNDIUtil.lookupObject(mockCtx, name);
        assertSame("Lookup should succeed when name equals the namespace", expected, actual);
    }

    @Test
    public void testLookupObjectNameWithLeadingAndTrailingSpacesIsRejected() throws NamingException {
        Context mockCtx = mock(Context.class);
        String name = " " + CoreConstants.JNDI_JAVA_NAMESPACE + "comp/env/foo";

        // OptionHelper treats a string that is *all* spaces as empty; a leading space is not trimmed,
        // therefore the security check will see the first character as a space and reject the name.
        thrown.expect(NamingException.class);
        thrown.expectMessage(startsWith(JNDIUtil.RESTRICTION_MSG));

        JNDIUtil.lookupObject(mockCtx, name);
    }
}
