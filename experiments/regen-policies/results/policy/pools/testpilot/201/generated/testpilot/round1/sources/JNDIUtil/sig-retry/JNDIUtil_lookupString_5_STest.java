package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Fixed test for {@link JNDIUtil#lookupString(javax.naming.Context, String)}.
 *
 * The original test used JNDI names that did not start with the required
 * {@code java:} prefix, causing {@link NamingException} to be thrown.
 * This version supplies valid JNDI names (e.g. {@code java:stringName}),
 * allowing the method to execute the mocked {@link Context} look‑ups.
 */
public class JNDIUtil_lookupString_5_STest {

    @Test
    public void testLookupString() throws NamingException {
        // 1. Null Context should yield null
        assertNull(JNDIUtil.lookupString(null, "java:anyName"));

        // 2. Context returns a String – the same String must be returned
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ctx.lookup("java:stringName")).thenReturn("expectedString");
        assertEquals("expectedString", JNDIUtil.lookupString(ctx, "java:stringName"));

        // 3. Context returns a non‑String object – its toString() value should be returned
        Mockito.when(ctx.lookup("java:intName")).thenReturn(123);
        assertEquals("123", JNDIUtil.lookupString(ctx, "java:intName"));
    }
}
