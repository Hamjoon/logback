package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_addOrReplaceShutdownHook_6_SBTest {

    /**
     * Retrieves the {@code Runnable} that a {@link Thread} was constructed with.
     * This uses reflection because {@code Thread#getTarget()} does not exist.
     */
    private static Runnable getThreadTarget(Thread thread) throws Exception {
        Field targetField = Thread.class.getDeclaredField("target");
        targetField.setAccessible(true);
        return (Runnable) targetField.get(thread);
    }

    @Test
    public void testAddOrReplaceShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a mock Runtime and replace the JVM singleton via reflection
        // -----------------------------------------------------------------
        Runtime originalRuntime = Runtime.getRuntime();
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        Field runtimeField = Runtime.class.getDeclaredField("currentRuntime");
        runtimeField.setAccessible(true);
        runtimeField.set(null, mockRuntime); // static field, hence null target

        try {
            // -----------------------------------------------------------------
            // 2. Build a Context and put an old shutdown‑hook thread into it
            // -----------------------------------------------------------------
            Context context = new ContextBase();
            context.setName("testContext");

            Thread oldThread = new Thread(() -> {}, "old-hook");
            context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, oldThread);

            // -----------------------------------------------------------------
            // 3. Create the ContextUtil instance (it extends ContextAwareBase)
            // -----------------------------------------------------------------
            ContextUtil util = new ContextUtil(context);

            // -----------------------------------------------------------------
            // 4. Prepare a mock ShutdownHook (it implements Runnable)
            // -----------------------------------------------------------------
            ShutdownHook newHook = Mockito.mock(ShutdownHook.class);
            // no further behaviour needed for this test

            // -----------------------------------------------------------------
            // 5. Invoke the method under test
            // -----------------------------------------------------------------
            util.addOrReplaceShutdownHook(newHook);

            // -----------------------------------------------------------------
            // 6. Verify interactions with the mocked Runtime
            // -----------------------------------------------------------------
            Mockito.verify(mockRuntime, Mockito.times(1)).removeShutdownHook(oldThread);

            // capture the thread that was added
            ArgumentCaptor<Thread> captor = ArgumentCaptor.forClass(Thread.class);
            Mockito.verify(mockRuntime, Mockito.times(1)).addShutdownHook(captor.capture());
            Thread addedThread = captor.getValue();

            // the thread must wrap the supplied hook and contain the context name
            assertThat(addedThread.getName(), containsString(context.getName()));
            assertSame(newHook, getThreadTarget(addedThread));

            // -----------------------------------------------------------------
            // 7. Verify that the context now holds the new thread
            // -----------------------------------------------------------------
            Object stored = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
            assertTrue(stored instanceof Thread);
            Thread storedThread = (Thread) stored;
            assertSame(newHook, getThreadTarget(storedThread));
            assertThat(storedThread.getName(), containsString(context.getName()));
        } finally {
            // -----------------------------------------------------------------
            // 8. Restore the original Runtime to avoid side‑effects for other tests
            // -----------------------------------------------------------------
            Field restoreRuntimeField = Runtime.class.getDeclaredField("currentRuntime");
            restoreRuntimeField.setAccessible(true);
            restoreRuntimeField.set(null, originalRuntime);
        }
    }
}
