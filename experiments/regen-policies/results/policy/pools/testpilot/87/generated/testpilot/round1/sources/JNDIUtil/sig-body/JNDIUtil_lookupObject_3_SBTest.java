package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupObject(Context, String)}.
 * The single test method covers the main execution paths:
 * <ul>
 *   <li>normal lookup with a non‑null context and a valid name</li>
 *   <li>null context returns {@code null}</li>
 *   <li>null / empty / blank name returns {@code null}</li>
 * </ul>
 */
public class JNDIUtil_lookupObject_3_SBTest {

    @Test
    public void testLookupObject() throws NamingException {
        // -----------------------------------------------------------------
        // 1. Normal lookup – the context returns a known object.
        // -----------------------------------------------------------------
        Context mockCtx = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/jdbc/MyDataSource";
        Object expected = new Object();

        // Configure the mock to return the expected object when lookup is called.
        Mockito.when(mockCtx.lookup(jndiName)).thenReturn(expected);

        // Invoke the method under test.
        Object actual = JNDIUtil.lookupObject(mockCtx, jndiName);

        // Verify that the returned object is exactly the one supplied by the mock.
        assertSame("lookupObject should return the object obtained from Context.lookup()", expected, actual);
        // Verify that lookup was called exactly once with the correct name.
        Mockito.verify(mockCtx, Mockito.times(1)).lookup(jndiName);

        // -----------------------------------------------------------------
        // 2. Null context – should return null without delegating to Context.
        // -----------------------------------------------------------------
        assertNull("lookupObject should return null when the Context argument is null",
                JNDIUtil.lookupObject(null, jndiName));

        // -----------------------------------------------------------------
        // 3. Null, empty or whitespace‑only name – should return null.
        // -----------------------------------------------------------------
        assertNull("lookupObject should return null for a null name",
                JNDIUtil.lookupObject(mockCtx, null));

        assertNull("lookupObject should return null for an empty name",
                JNDIUtil.lookupObject(mockCtx, ""));

        assertNull("lookupObject should return null for a name consisting only of spaces",
                JNDIUtil.lookupObject(mockCtx, "   "));
    }
}
