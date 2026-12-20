package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

public class JNDIUtil_lookupString_5_STest {

    @Test
    public void testLookupString() throws NamingException {
        // 1. Null Context should yield null
        assertNull(JNDIUtil.lookupString(null, "anyName"));

        // 2. Context returns a String – the same String must be returned
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(ctx.lookup("stringName")).thenReturn("expectedString");
        assertEquals("expectedString", JNDIUtil.lookupString(ctx, "stringName"));

        // 3. Context returns a non‑String object – its toString() value should be returned
        Mockito.when(ctx.lookup("intName")).thenReturn(123);
        assertEquals("123", JNDIUtil.lookupString(ctx, "intName"));
    }
}
