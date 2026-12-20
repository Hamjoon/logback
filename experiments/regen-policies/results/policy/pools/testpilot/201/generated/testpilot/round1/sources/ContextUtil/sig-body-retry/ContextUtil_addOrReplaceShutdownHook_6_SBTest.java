package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_addOrReplaceShutdownHook_6_SBTest {

    @Test
    public void testAddOrReplaceShutdownHook() {
        // ----- Arrange -------------------------------------------------------
        // Real context so that objects can be stored/retrieved
        Context context = new ContextBase();
        context.setName("testContext");

        // ContextUtil under test – it requires a Context in the constructor
        ContextUtil util = new ContextUtil(context);

        // Mock Runtime and static method Runtime.getRuntime()
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);

            // Mock ShutdownHook (just a Runnable)
            ShutdownHook hook = Mockito.mock(ShutdownHook.class);

            // ----- First invocation (no previous hook) -----------------------
            util.addOrReplaceShutdownHook(hook);

            // Capture the thread that was added
            ArgumentCaptor<Thread> addCaptor = ArgumentCaptor.forClass(Thread.class);
            Mockito.verify(mockRuntime).addShutdownHook(addCaptor.capture());
            Thread firstThread = addCaptor.getValue();

            // No removal should have happened
            Mockito.verify(mockRuntime, Mockito.never()).removeShutdownHook(Mockito.any());

            // Verify thread properties
            assertNotNull(firstThread);
            assertThat(firstThread.getName(), containsString("Logback shutdown hook [testContext]"));
            // The thread should not be started yet
            assertFalse(firstThread.isAlive());

            // ----- Second invocation (existing hook present) -----------------
            // Reset interactions on the mock Runtime
            Mockito.reset(mockRuntime);
            mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);

            // Call again – this should remove the old thread and add a new one
            util.addOrReplaceShutdownHook(hook);

            // Capture removal
            ArgumentCaptor<Thread> removeCaptor = ArgumentCaptor.forClass(Thread.class);
            Mockito.verify(mockRuntime).removeShutdownHook(removeCaptor.capture());
            Thread removedThread = removeCaptor.getValue();

            // Capture addition of the new thread
            ArgumentCaptor<Thread> secondAddCaptor = ArgumentCaptor.forClass(Thread.class);
            Mockito.verify(mockRuntime).addShutdownHook(secondAddCaptor.capture());
            Thread secondThread = secondAddCaptor.getValue();

            // Verify that the removed thread is exactly the one stored earlier
            assertSame("The previously registered shutdown hook thread should be removed",
                    firstThread, removedThread);

            // Verify the new thread is a different instance but has the same naming pattern
            assertNotSame("A new shutdown hook thread should be created", firstThread, secondThread);
            assertThat(secondThread.getName(), containsString("Logback shutdown hook [testContext]"));
            assertFalse(secondThread.isAlive());

            // Finally, ensure the context now holds the new thread
            Object stored = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
            assertSame("Context should store the newly added shutdown hook thread",
                    secondThread, stored);
        }
    }
}
