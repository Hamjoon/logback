package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupObject(Context, String)}.
 */
public class JNDIUtil_lookupObject_3_STest {

    @Test
    public void testLookupObject() throws Exception {
        // -------------------------------------------------
        // 1. Successful lookup returns the object from the Context
        // -------------------------------------------------
        Context mockCtx = Mockito.mock(Context.class);
        String goodName = "java:comp/env/jdbc/MyDS";
        String expectedObject = "myObject";

        Mockito.when(mockCtx.lookup(goodName)).thenReturn(expectedObject);

        Object result = JNDIUtil.lookupObject(mockCtx, goodName);
        assertEquals("The object returned by lookupObject should be the one supplied by the Context",
                expectedObject, result);

        // -------------------------------------------------
        // 2. When the Context throws NamingException, the exception propagates
        // -------------------------------------------------
        String badName = "java:comp/env/jdbc/BadDS";
        NamingException namingException = new NamingException("resource not found");
        Mockito.when(mockCtx.lookup(badName)).thenThrow(namingException);

        try {
            JNDIUtil.lookupObject(mockCtx, badName);
            fail("Expected NamingException to be thrown");
        } catch (NamingException e) {
            // Verify that the same exception (or at least its message) is received
            assertThat(e.getMessage(), Matchers.containsString("resource not found"));
        }

        // -------------------------------------------------
        // 3. Null Context should result in a null return value (no exception)
        // -------------------------------------------------
        Object nullResult = JNDIUtil.lookupObject(null, "anyName");
        assertNull("lookupObject should return null when the supplied Context is null", nullResult);
    }
}
