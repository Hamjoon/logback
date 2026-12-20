package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextUtil_addOrReplaceShutdownHook_6_SBDTest {

    @Test
    public void testAddOrReplaceShutdownHook() {
        // ------------------------------------------------------------
        // 1. Prepare a Context and the ContextUtil under test
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        context.setName("testContext");
        ContextUtil util = new ContextUtil(context);

        // ------------------------------------------------------------
        // 2. First registration – no previous hook should exist
        // ------------------------------------------------------------
        ShutdownHook hook1 = Mockito.mock(ShutdownHook.class);
        util.addOrReplaceShutdownHook(hook1);

        // The thread must be stored in the context under the well‑known key
        Object stored1 = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("First shutdown hook thread should be stored", stored1);
        assertTrue("Stored object must be a Thread", stored1 instanceof Thread);
        Thread thread1 = (Thread) stored1;

        // The thread name must contain the context name (as per implementation)
        assertTrue("Thread name should contain context name",
                thread1.getName().contains(context.getName()));

        // ------------------------------------------------------------
        // 3. Second registration – the previous thread must be replaced
        // ------------------------------------------------------------
        ShutdownHook hook2 = Mockito.mock(ShutdownHook.class);
        util.addOrReplaceShutdownHook(hook2);

        Object stored2 = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Second shutdown hook thread should be stored", stored2);
        assertTrue("Stored object must be a Thread", stored2 instanceof Thread);
        Thread thread2 = (Thread) stored2;

        // The new thread must be a different instance from the first one
        assertNotSame("A new thread should replace the old one", thread1, thread2);

        // The new thread must also contain the context name in its name
        assertTrue("New thread name should contain context name",
                thread2.getName().contains(context.getName()));

        // Verify that the original hook has not been executed automatically
        Mockito.verifyZeroInteractions(hook1);
        Mockito.verifyZeroInteractions(hook2);
    }
}
