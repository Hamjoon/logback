package ch.qos.logback.core.util;

import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_addOrReplaceShutdownHook_6_STest {

    @Test
    public void testAddOrReplaceShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // 1. Reset the internal shutdown‑hook registry so the test is isolated.
        // -----------------------------------------------------------------
        Field mapField = ContextUtil.class.getDeclaredField("shutdownHooks");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Thread> hookMap = (Map<String, Thread>) mapField.get(null);
        hookMap.clear();

        // -----------------------------------------------------------------
        // 2. Register the first mock hook and verify that a thread is stored.
        // -----------------------------------------------------------------
        ContextUtil util = new ContextUtil();               // <-- obtain an instance
        ShutdownHook firstHook = Mockito.mock(ShutdownHook.class);
        util.addOrReplaceShutdownHook(firstHook);           // use the instance

        assertEquals("Exactly one hook should be registered", 1, hookMap.size());
        Thread firstThread = hookMap.get(firstHook.getClass().getName());
        assertNotNull("Thread for the first hook must be present", firstThread);
        assertEquals("Thread name must match hook class name",
                firstHook.getClass().getName(), firstThread.getName());

        // -----------------------------------------------------------------
        // 3. Register a second hook of the same class – the previous thread must be replaced.
        // -----------------------------------------------------------------
        ShutdownHook secondHook = Mockito.mock(ShutdownHook.class);
        util.addOrReplaceShutdownHook(secondHook);          // reuse the same instance

        assertEquals("Map size must stay 1 after replacement", 1, hookMap.size());
        Thread secondThread = hookMap.get(secondHook.getClass().getName());
        assertNotNull("Thread for the second hook must be present", secondThread);
        assertEquals("Thread name must match hook class name",
                secondHook.getClass().getName(), secondThread.getName());
        assertNotSame("A new Thread instance must replace the old one", firstThread, secondThread);

        // -----------------------------------------------------------------
        // 4. Simulate JVM shutdown by invoking the stored thread's run method.
        //    Verify that only the most‑recent hook is executed.
        // -----------------------------------------------------------------
        secondThread.run();                     // runs the hook in the current thread
        Mockito.verify(secondHook).run();       // the second hook must have been called
        Mockito.verify(firstHook, Mockito.never()).run(); // the first hook must NOT be called
    }
}
