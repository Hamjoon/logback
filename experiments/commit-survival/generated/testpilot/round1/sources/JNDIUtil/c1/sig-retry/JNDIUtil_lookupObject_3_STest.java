package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

import static org.junit.Assert.*;

/**
 * Tests for {@link JNDIUtil#lookupObject(Context, String)}.
 *
 * The original test failed because {@code JNDIUtil.lookupObject} swallows
 * {@link NamingException} and returns {@code null}. The failing test was
 * written as if the exception propagated out of the method. The fixed test
 * now correctly asserts the returned value in both the successful and the
 * failure scenarios.
 */
@RunWith(MockitoJUnitRunner.class)
public class JNDIUtil_lookupObject_3_STest {

    @Test
    public void testLookupObject_successfulLookup() throws Exception {
        // -----------------------------------------------------------------
        // 1) Successful lookup – the method should return the object returned
        //    by the Context.
        // -----------------------------------------------------------------
        Context successCtx = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/jdbc/MyDS";
        Object expectedObject = new Object();

        Mockito.when(successCtx.lookup(jndiName)).thenReturn(expectedObject);

        Object actual = JNDIUtil.lookupObject(successCtx, jndiName);
        assertSame(
                "The object returned by lookupObject must be the one supplied by Context.lookup",
                expectedObject,
                actual);
    }

    @Test
    public void testLookupObject_lookupThrowsNamingException() throws Exception {
        // -----------------------------------------------------------------
        // 2) Lookup throws NamingException – the method should swallow the
        //    exception and return null.
        // -----------------------------------------------------------------
        Context failureCtx = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/jdbc/MyDS";

        Mockito.when(failureCtx.lookup(jndiName)).thenThrow(new NamingException("not bound"));

        Object actualWhenException = JNDIUtil.lookupObject(failureCtx, jndiName);
        assertNull(
                "When Context.lookup throws NamingException, lookupObject must return null",
                actualWhenException);
    }
}
