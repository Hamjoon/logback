package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.Context;
import javax.naming.NamingException;
import org.mockito.Mockito;

public class JNDIUtil_lookupObject_3_SBTest {

    @Test
    public void testLookupObject() throws NamingException {
        // 1. Null context should return null
        assertNull(JNDIUtil.lookupObject(null, "someName"));

        // 2. Null name should return null
        Context mockCtx1 = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx1, null));

        // 3. Empty name should return null
        Context mockCtx2 = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx2, ""));

        // 4. Valid lookup should delegate to Context.lookup and return the result
        Context mockCtx3 = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/jdbc/MyDS";
        String expectedObject = "myObject";

        Mockito.when(mockCtx3.lookup(jndiName)).thenReturn(expectedObject);

        Object actual = JNDIUtil.lookupObject(mockCtx3, jndiName);
        assertEquals(expectedObject, actual);

        // Verify that lookup was invoked exactly once with the correct name
        Mockito.verify(mockCtx3, Mockito.times(1)).lookup(jndiName);
    }
}
