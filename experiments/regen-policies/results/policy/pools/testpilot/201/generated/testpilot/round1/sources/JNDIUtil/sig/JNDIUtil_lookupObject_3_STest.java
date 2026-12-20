package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupObject(Context, String)}.
 */
public class JNDIUtil_lookupObject_3_STest {

    @Test
    public void testLookupObject() throws Exception {
        final String jndiName = "java:comp/env/jdbc/MyDS";

        // -------------------------------------------------
        // 1) Successful lookup – the object returned by the mock
        //    Context should be returned unchanged.
        // -------------------------------------------------
        Context successCtx = Mockito.mock(Context.class);
        Object expectedObject = new Object();
        Mockito.when(successCtx.lookup(jndiName)).thenReturn(expectedObject);

        Object actualSuccess = JNDIUtil.lookupObject(successCtx, jndiName);
        assertSame("lookupObject should return the object obtained from Context.lookup()", expectedObject, actualSuccess);

        // -------------------------------------------------
        // 2) Lookup throws NamingException – lookupObject should
        //    swallow the exception and return null.
        // -------------------------------------------------
        Context failingCtx = Mockito.mock(Context.class);
        Mockito.when(failingCtx.lookup(jndiName)).thenThrow(new NamingException("resource not bound"));

        Object actualFailure = JNDIUtil.lookupObject(failingCtx, jndiName);
        assertNull("lookupObject should return null when Context.lookup throws NamingException", actualFailure);

        // -------------------------------------------------
        // 3) Null Context – method should also return null.
        // -------------------------------------------------
        Object actualNullCtx = JNDIUtil.lookupObject(null, jndiName);
        assertNull("lookupObject should return null when the supplied Context is null", actualNullCtx);
    }
}
