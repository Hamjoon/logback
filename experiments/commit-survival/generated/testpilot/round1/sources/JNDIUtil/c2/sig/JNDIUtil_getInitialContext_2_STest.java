package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 */
public class JNDIUtil_getInitialContext_2_STest {

    @Test
    public void testGetInitialContext() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal case – an empty Hashtable should yield a non‑null Context.
        // -----------------------------------------------------------------
        Hashtable<Object, Object> emptyProps = new Hashtable<>();
        Context ctx = JNDIUtil.getInitialContext(emptyProps);
        assertNotNull("The returned Context must not be null", ctx);
        // The concrete class is implementation‑specific, but it must implement Context.
        assertThat(ctx, Matchers.instanceOf(Context.class));

        // -----------------------------------------------------------------
        // 2) Error case – an invalid INITIAL_CONTEXT_FACTORY should cause a
        //    NamingException to be thrown.
        // -----------------------------------------------------------------
        Hashtable<Object, Object> badProps = new Hashtable<>();
        badProps.put(Context.INITIAL_CONTEXT_FACTORY, "non.existent.Factory");
        try {
            JNDIUtil.getInitialContext(badProps);
            fail("Expected NamingException because the factory class does not exist");
        } catch (NamingException e) {
            // Expected path – verify that the message mentions the bogus factory name.
            assertThat(e.getMessage(), Matchers.containsString("non.existent.Factory"));
        }
    }
}
