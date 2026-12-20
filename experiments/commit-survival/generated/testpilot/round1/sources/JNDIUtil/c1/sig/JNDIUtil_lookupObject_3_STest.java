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
        // -----------------------------------------------------------------
        // 1) Successful lookup – the method should return the object returned
        //    by the Context.
        // -----------------------------------------------------------------
        Context successCtx = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/jdbc/MyDS";
        Object expectedObject = new Object();

        Mockito.when(successCtx.lookup(jndiName)).thenReturn(expectedObject);

        Object actual = JNDIUtil.lookupObject(successCtx, jndiName);
        assertSame("The object returned by lookupObject must be the one supplied by Context.lookup",
                expectedObject, actual);

        // -----------------------------------------------------------------
        // 2) Lookup throws NamingException – the method should swallow the
        //    exception and return null.
        // -----------------------------------------------------------------
        Context failureCtx = Mockito.mock(Context.class);
        Mockito.when(failureCtx.lookup(jndiName)).thenThrow(new NamingException("not bound"));

        Object actualWhenException = JNDIUtil.lookupObject(failureCtx, jndiName);
        assertNull("When Context.lookup throws NamingException, lookupObject must return null",
                actualWhenException);
    }
}
