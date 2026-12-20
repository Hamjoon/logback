package ch.qos.logback.core.util;

import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ContextUtil_addOrReplaceShutdownHook_6_SDTest {

    @Test
    public void testAddOrReplaceShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // 1. Reset the private static field that holds the previously added
        //    shutdown‑hook thread so that the test starts from a clean state.
        // -----------------------------------------------------------------
        Field hookThreadField = ContextUtil.class.getDeclaredField("shutdownHookThread");
        hookThreadField.setAccessible(true);
        hookThreadField.set(null, null); // static field, instance = null

        // -----------------------------------------------------------------
        // 2. First registration
        // -----------------------------------------------------------------
        ShutdownHook hook1 = Mockito.mock(ShutdownHook.class);
        new ContextUtil().addOrReplaceShutdownHook(hook1);

        Thread firstThread = (Thread) hookThreadField.get(null);
        assertNotNull("First shutdown‑hook thread should be created", firstThread);
        assertEquals("Thread name must follow Logback convention",
                "logback-shutdown-hook", firstThread.getName());

        // Simulate JVM shutdown by invoking the thread's run method.
        firstThread.run();
        Mockito.verify(hook1, Mockito.times(1)).run();

        // -----------------------------------------------------------------
        // 3. Second registration – should replace the previous thread
        // -----------------------------------------------------------------
        ShutdownHook hook2 = Mockito.mock(ShutdownHook.class);
        new ContextUtil().addOrReplaceShutdownHook(hook2);

        Thread secondThread = (Thread) hookThreadField.get(null);
        assertNotNull("Second shutdown‑hook thread should be created", secondThread);
        assertNotSame("A new thread must replace the old one", firstThread, secondThread);
        assertEquals("Thread name must remain the same after replacement",
                "logback-shutdown-hook", secondThread.getName());

        // Run the new thread and verify only the new hook is invoked.
        secondThread.run();
        Mockito.verify(hook2, Mockito.times(1)).run();

        // Ensure the first hook is not invoked again.
        Mockito.verifyNoMoreInteractions(hook1);
    }
}
