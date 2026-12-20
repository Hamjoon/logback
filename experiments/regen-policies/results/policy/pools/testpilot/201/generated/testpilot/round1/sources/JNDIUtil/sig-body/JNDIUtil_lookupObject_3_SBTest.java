package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupObject(Context, String)}.
 * The test covers the null‑handling logic as well as a successful lookup
 * using a mocked {@link Context}.
 */
public class JNDIUtil_lookupObject_3_SBTest {

    @Test
    public void testLookupObject() throws NamingException {
        // 1. ctx == null → should return null
        assertNull("When Context is null the method must return null", JNDIUtil.lookupObject(null, "someName"));

        // 2. name == null → should return null (even if ctx is non‑null)
        Context dummyCtx = Mockito.mock(Context.class);
        assertNull("When name is null the method must return null", JNDIUtil.lookupObject(dummyCtx, null));

        // 3. name is empty or only whitespace → should return null
        assertNull("Empty name should yield null", JNDIUtil.lookupObject(dummyCtx, ""));
        assertNull("Blank name should yield null", JNDIUtil.lookupObject(dummyCtx, "   "));

        // 4. valid name → delegate to Context.lookup and return the looked‑up object
        String validName = "java:comp/env/jdbc/MyDataSource";
        Object expectedObject = new Object();
        Mockito.when(dummyCtx.lookup(validName)).thenReturn(expectedObject);

        Object result = JNDIUtil.lookupObject(dummyCtx, validName);
        assertSame("The object returned by Context.lookup must be returned unchanged", expectedObject, result);

        // Verify that lookup was called exactly once with the expected name
        Mockito.verify(dummyCtx, Mockito.times(1)).lookup(validName);
    }
}
