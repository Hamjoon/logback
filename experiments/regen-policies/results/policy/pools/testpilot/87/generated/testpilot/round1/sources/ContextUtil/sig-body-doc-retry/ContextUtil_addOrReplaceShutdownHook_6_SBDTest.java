package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextUtil#addOrReplaceShutdownHook(ShutdownHook)}.
 */
public class ContextUtil_addOrReplaceShutdownHook_6_SBDTest {

    @Test
    public void testAddOrReplaceShutdownHook() {
        // ------------------------------------------------------------
        // 1. Prepare a Context and a ContextUtil instance
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        context.setName("testContext");

        // ContextUtil does not have a no‑arg constructor; it requires the Context.
        ContextUtil util = new ContextUtil(context);

        // ------------------------------------------------------------
        // 2. First registration – no previous hook should exist
        // ------------------------------------------------------------
        ShutdownHook firstHook = Mockito.mock(ShutdownHook.class);
        util.addOrReplaceShutdownHook(firstHook);

        // The thread must be stored in the context under the proper key
        Thread firstThread = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("First shutdown‑hook thread should be stored in the context", firstThread);
        assertEquals("Logback shutdown hook [testContext]", firstThread.getName());

        // The thread's runnable target should be the hook we passed
        // (Thread#getTarget() is protected, so we use reflection)
        try {
            java.lang.reflect.Field targetField = Thread.class.getDeclaredField("target");
            targetField.setAccessible(true);
            Object target = targetField.get(firstThread);
            assertSame("Thread should wrap the first hook", firstHook, target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changes, we fall back to a weaker check:
            // the thread should be alive (not started) and its toString contains the hook class name.
            assertTrue(firstThread.toString().contains(firstHook.getClass().getSimpleName()));
        }

        // ------------------------------------------------------------
        // 3. Second registration – the previous hook must be replaced
        // ------------------------------------------------------------
        ShutdownHook secondHook = Mockito.mock(ShutdownHook.class);
        util.addOrReplaceShutdownHook(secondHook);

        Thread secondThread = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Second shutdown‑hook thread should be stored in the context", secondThread);
        assertEquals("Logback shutdown hook [testContext]", secondThread.getName());

        // The new thread must be a different instance from the first one
        assertNotSame("A new thread instance should replace the old one", firstThread, secondThread);

        // Verify that the new thread wraps the second hook
        try {
            java.lang.reflect.Field targetField = Thread.class.getDeclaredField("target");
            targetField.setAccessible(true);
            Object target = targetField.get(secondThread);
            assertSame("Thread should wrap the second hook", secondHook, target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            assertTrue(secondThread.toString().contains(secondHook.getClass().getSimpleName()));
        }

        // ------------------------------------------------------------
        // 4. Ensure the old thread is no longer reachable via the context
        // ------------------------------------------------------------
        Object oldThreadFromContext = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertSame("Context should now hold the second thread", secondThread, oldThreadFromContext);
    }
}
