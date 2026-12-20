package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupString(Context, String)}.
 * The single test method verifies the normal string lookup,
 * the handling of a non‑String result (ClassCastException) and
 * the propagation of a NamingException from the underlying Context.
 */
public class JNDIUtil_lookupString_5_SBTest {

    @Test
    public void testLookupString() throws Exception {
        // Arrange: create a mock Context
        Context ctx = Mockito.mock(Context.class);

        // 1) Normal case – lookup returns a String
        Mockito.when(ctx.lookup("valid")).thenReturn("hello world");
        String value = JNDIUtil.lookupString(ctx, "valid");
        assertEquals("hello world", value);

        // 2) Non‑String result – should cause a ClassCastException
        Mockito.when(ctx.lookup("nonString")).thenReturn(12345);
        try {
            JNDIUtil.lookupString(ctx, "nonString");
            fail("Expected ClassCastException when lookup returns a non‑String");
        } catch (ClassCastException e) {
            // expected
        }

        // 3) Underlying Context throws NamingException – should be propagated
        NamingException namingEx = new NamingException("lookup failed");
        Mockito.when(ctx.lookup("throwsException")).thenThrow(namingEx);
        try {
            JNDIUtil.lookupString(ctx, "throwsException");
            fail("Expected NamingException to be propagated");
        } catch (NamingException e) {
            assertSame("NamingException should be the same instance thrown by the mock",
                       namingEx, e);
        }
    }
}
