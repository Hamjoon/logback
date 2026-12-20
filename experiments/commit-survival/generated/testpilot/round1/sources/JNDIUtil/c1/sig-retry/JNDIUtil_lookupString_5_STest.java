package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupString(Context, String)}.
 * The single test method covers several scenarios:
 * <ul>
 *   <li>null Context returns null</li>
 *   <li>lookup returning a String returns that String</li>
 *   <li>lookup returning a non‑String (e.g., Integer) returns its {@code toString()}</li>
 *   <li>lookup returning null yields null</li>
 * </ul>
 */
public class JNDIUtil_lookupString_5_STest {

    @Test
    public void testLookupString() throws NamingException {
        // 1. Null Context should yield null
        assertNull("When Context is null the result must be null",
                JNDIUtil.lookupString(null, "java:anyName"));

        // 2. Prepare a mock Context
        Context mockCtx = Mockito.mock(Context.class);

        // 2a. Lookup returns a String
        Mockito.when(mockCtx.lookup("java:stringName")).thenReturn("stringValue");
        assertEquals("stringValue", JNDIUtil.lookupString(mockCtx, "java:stringName"));

        // 2b. Lookup returns a non‑String (Integer)
        Mockito.when(mockCtx.lookup("java:intName")).thenReturn(123);
        assertEquals("123", JNDIUtil.lookupString(mockCtx, "java:intName"));

        // 2c. Lookup returns null
        Mockito.when(mockCtx.lookup("java:nullName")).thenReturn(null);
        assertNull(JNDIUtil.lookupString(mockCtx, "java:nullName"));

        // Verify that the mock was called with the expected names
        Mockito.verify(mockCtx).lookup("java:stringName");
        Mockito.verify(mockCtx).lookup("java:intName");
        Mockito.verify(mockCtx).lookup("java:nullName");
    }
}
