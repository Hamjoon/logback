package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupString(Context, String)}.
 *
 * The test covers the following scenarios in a single @Test method:
 * <ul>
 *   <li>Lookup returns a String – the same value is returned.</li>
 *   <li>Lookup returns {@code null} – the method returns {@code null}.</li>
 *   <li>Lookup returns a non‑String object – the method returns {@code toString()} of that object.</li>
 *   <li>Lookup throws a {@link NamingException} – the exception is propagated.</li>
 * </ul>
 */
public class JNDIUtil_lookupString_5_STest {

    @Test
    public void testLookupString() throws Exception {
        // Arrange – create a mock Context with predefined behaviours
        Context ctx = Mockito.mock(Context.class);
        // JNDIUtil expects names to start with "java:"
        Mockito.when(ctx.lookup("java:string")).thenReturn("value");
        Mockito.when(ctx.lookup("java:null")).thenReturn(null);
        Mockito.when(ctx.lookup("java:int")).thenReturn(Integer.valueOf(42));
        Mockito.when(ctx.lookup("java:exception")).thenThrow(new NamingException("boom"));

        // Act & Assert – String value is returned unchanged
        assertEquals("value", JNDIUtil.lookupString(ctx, "java:string"));

        // Act & Assert – null lookup yields null
        assertNull(JNDIUtil.lookupString(ctx, "java:null"));

        // Act & Assert – non‑String object is converted via toString()
        assertEquals("42", JNDIUtil.lookupString(ctx, "java:int"));

        // Act & Assert – NamingException is propagated
        try {
            JNDIUtil.lookupString(ctx, "java:exception");
            fail("Expected NamingException to be thrown");
        } catch (NamingException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
