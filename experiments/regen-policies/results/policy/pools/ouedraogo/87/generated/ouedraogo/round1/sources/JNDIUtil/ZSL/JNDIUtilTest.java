package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class JNDIUtilTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* --------------------------------------------------------------------- */
    /*  Tests for getInitialContext()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void getInitialContext_withoutProperties_returnsInitialContext() throws Exception {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext should not be null", ctx);
        assertTrue("Returned object should be an instance of InitialContext",
                ctx instanceof InitialContext);
    }

    @Test
    public void getInitialContext_withProperties_returnsInitialContext() throws Exception {
        Hashtable<String, String> props = new Hashtable<>();
        props.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.fscontext.RefFSContextFactory");
        Context ctx = JNDIUtil.getInitialContext(props);
        assertNotNull("InitialContext with properties should not be null", ctx);
        assertTrue("Returned object should be an instance of InitialContext",
                ctx instanceof InitialContext);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for jndiNameSecurityCheck                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void jndiNameSecurityCheck_acceptsValidName() throws Exception {
        // The constant value is defined in CoreConstants; we just use it.
        String validName = CoreConstants.JNDI_JAVA_NAMESPACE + "my/resource";
        // Should not throw
        JNDIUtil.jndiNameSecurityCheck(validName);
    }

    @Test
    public void jndiNameSecurityCheck_rejectsInvalidName() throws Exception {
        String invalidName = "invalid/name";
        thrown.expect(NamingException.class);
        thrown.expectMessage(containsString(JNDIUtil.RESTRICTION_MSG));
        JNDIUtil.jndiNameSecurityCheck(invalidName);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for lookupObject                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void lookupObject_nullContext_returnsNull() throws Exception {
        Object result = JNDIUtil.lookupObject(null, CoreConstants.JNDI_JAVA_NAMESPACE + "foo");
        assertNull(result);
    }

    @Test
    public void lookupObject_nullOrEmptyName_returnsNull() throws Exception {
        Context mockCtx = mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx, null));
        assertNull(JNDIUtil.lookupObject(mockCtx, ""));
        assertNull(JNDIUtil.lookupObject(mockCtx, "   "));
    }

    @Test
    public void lookupObject_invalidName_throwsNamingException() throws Exception {
        Context mockCtx = mock(Context.class);
        String badName = "bad/name";

        thrown.expect(NamingException.class);
        thrown.expectMessage(containsString(JNDIUtil.RESTRICTION_MSG));
        JNDIUtil.lookupObject(mockCtx, badName);
    }

    @Test
    public void lookupObject_validName_delegatesToContextLookup() throws Exception {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "service";
        Object expected = new Object();

        when(mockCtx.lookup(name)).thenReturn(expected);

        Object result = JNDIUtil.lookupObject(mockCtx, name);
        assertSame("lookupObject should return the object supplied by Context.lookup", expected, result);
        verify(mockCtx, times(1)).lookup(name);
    }

    @Test
    public void lookupObject_contextLookupThrows_propagatesException() throws Exception {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "boom";
        NamingException cause = new NamingException("boom!");

        when(mockCtx.lookup(name)).thenThrow(cause);

        thrown.expect(NamingException.class);
        thrown.expectMessage("boom!");
        JNDIUtil.lookupObject(mockCtx, name);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for lookupString                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void lookupString_validStringReturned() throws Exception {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "stringValue";
        String expected = "hello world";

        when(mockCtx.lookup(name)).thenReturn(expected);

        String result = JNDIUtil.lookupString(mockCtx, name);
        assertEquals("lookupString should cast and return the string value", expected, result);
    }

    @Test
    public void lookupString_nonStringObject_throwsClassCastException() throws Exception {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "nonString";
        Integer notAString = 123;

        when(mockCtx.lookup(name)).thenReturn(notAString);

        thrown.expect(ClassCastException.class);
        JNDIUtil.lookupString(mockCtx, name);
    }

    @Test
    public void lookupString_nullResult_returnsNull() throws Exception {
        Context mockCtx = mock(Context.class);
        String name = CoreConstants.JNDI_JAVA_NAMESPACE + "nullValue";

        when(mockCtx.lookup(name)).thenReturn(null);

        String result = JNDIUtil.lookupString(mockCtx, name);
        assertNull("lookupString should return null when the underlying lookup returns null", result);
    }
}
