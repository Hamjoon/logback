package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 */
public class JNDIUtil_getInitialContext_2_SBTest {

    @Test
    public void testGetInitialContext() throws NamingException {
        // -------------------------------------------------
        // 1. Verify that a non‑null Hashtable is passed through
        //    to the created InitialContext and can be retrieved
        //    via Context#getEnvironment().
        // -------------------------------------------------
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.example.MockFactory");
        env.put("customKey", "customValue");

        Context ctx = JNDIUtil.getInitialContext(env);
        assertNotNull("Context should not be null", ctx);

        Hashtable<?, ?> returnedEnv = ctx.getEnvironment();
        assertEquals("Factory should be preserved",
                "com.example.MockFactory", returnedEnv.get(Context.INITIAL_CONTEXT_FACTORY));
        assertEquals("Custom key/value should be preserved",
                "customValue", returnedEnv.get("customKey"));

        // -------------------------------------------------
        // 2. Verify that passing a null Hashtable does not
        //    throw and still returns a valid Context.
        // -------------------------------------------------
        Context ctxNull = JNDIUtil.getInitialContext(null);
        assertNotNull("Context returned for null props should not be null", ctxNull);
        // The default environment should not contain the custom key we used above.
        assertNull("Default environment must not contain customKey",
                ctxNull.getEnvironment().get("customKey"));

        // Clean up resources
        ctx.close();
        ctxNull.close();
    }
}
