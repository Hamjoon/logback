package ch.qos.logback.core.util;

import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ContextUtil_addOrReplaceShutdownHook_6_SDTest {

    @Test
    public void testAddOrReplaceShutdownHook() throws Exception {
        // Reset the internal static field that holds the registered shutdown hook thread.
        Field shutdownHookThreadField = ContextUtil.class.getDeclaredField("shutdownHookThread");
        shutdownHookThreadField.setAccessible(true);
        shutdownHookThreadField.set(null, null);

        // First shutdown hook registration.
        ShutdownHook firstHook = Mockito.mock(ShutdownHook.class);
        ContextUtil.addOrReplaceShutdownHook(firstHook);
        Object firstThread = shutdownHookThreadField.get(null);
        assertNotNull("The shutdown hook thread should be set after first registration", firstThread);
        assertSame("The stored thread should be the first hook instance", firstHook, firstThread);

        // Second shutdown hook registration – should replace the first one.
        ShutdownHook secondHook = Mockito.mock(ShutdownHook.class);
        ContextUtil.addOrReplaceShutdownHook(secondHook);
        Object secondThread = shutdownHookThreadField.get(null);
        assertNotNull("The shutdown hook thread should be set after second registration", secondThread);
        assertSame("The stored thread should be the second hook instance", secondHook, secondThread);
        assertNotSame("The second registration should replace the first thread", firstThread, secondThread);
    }
}
