package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

public class JNDIUtil_lookupObject_3_SBTest {

    @Test
    public void testLookupObject() throws NamingException {
        // 1. ctx is null -> should return null
        assertNull(JNDIUtil.lookupObject(null, "java:comp/env/jdbc/MyDB"));

        // 2. name is null -> should return null
        Context mockCtx1 = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx1, null));

        // 3. name is empty -> should return null
        Context mockCtx2 = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx2, ""));

        // 4. valid context and name -> should return the looked‑up object
        Context mockCtx3 = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/jdbc/MyDB";
        Object expectedObject = new Object();
        Mockito.when(mockCtx3.lookup(jndiName)).thenReturn(expectedObject);

        Object actual = JNDIUtil.lookupObject(mockCtx3, jndiName);
        assertSame("The object returned by lookupObject should be the one provided by Context.lookup",
                expectedObject, actual);

        // Verify that lookup was invoked exactly once with the correct name
        Mockito.verify(mockCtx3, Mockito.times(1)).lookup(jndiName);
    }
}
