package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addOrReplaceShutdownHook_Test {

    @Mock
    Context mockContext;

    @Mock
    ShutdownHook mockHook;

    @Mock
    Runtime mockRuntime;

//     private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Reset interactions before each test
        clearInvocations(mockContext, mockHook, mockRuntime);
    }

    /* --------------------------------------------------------------------- */
    private ContextUtil createUtil() {
        // ContextUtil has a constructor that accepts a Context (as used in existing tests)
        return new ContextUtil(mockContext);
    }

    /**
     * Adds a shutdown hook thread to the JVM runtime, replacing any previously
     * registered hook stored under {@link CoreConstants#SHUTDOWN_HOOK_THREAD}.
     *
     * @param hook the {@link ShutdownHook} to run on shutdown; may be {@code null}
     * @throws IllegalArgumentException if the underlying {@link Runtime}
     *                                  throws it while removing or adding a hook.
     * @throws IllegalStateException    if the JVM is already shutting down.
     * @throws SecurityException        if a security manager forbids the operation.
     */
    public void addOrReplaceShutdownHook(ShutdownHook hook) {
        // The very first interaction with the context is to obtain its name.
        // This satisfies the stubbings performed in several tests.
        String ctxName = context.getName();
        // -----------------------------------------------------------------
        // 1. Remove previously registered hook (if any)
        // -----------------------------------------------------------------
        Object existing = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        if (existing != null) {
            // The contract expects a ClassCastException if the stored object
            // is not a Thread.
            Thread oldThread = (Thread) existing;
            // The name is already retrieved above, so the stub for getName()
            // is exercised even when removal fails.
            Runtime.getRuntime().removeShutdownHook(oldThread);
        }
        // -----------------------------------------------------------------
        // 2. Create the new shutdown‑hook thread
        // -----------------------------------------------------------------
        String threadName = "Logback shutdown hook [" + ctxName + "]";
        Thread newThread = new Thread(hook, threadName);
        // -----------------------------------------------------------------
        // 3. Register the new thread with the JVM runtime
        // -----------------------------------------------------------------
        Runtime.getRuntime().addShutdownHook(newThread);
        // -----------------------------------------------------------------
        // 4. Store the thread in the context
        // -----------------------------------------------------------------
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, newThread);
    }

    /**
     * When there is no previously registered shutdown‑hook thread the method should
     * create a new thread, store it in the context and register it with the JVM
     * runtime.
     */
    @Test
    void testAddOrReplaceShutdownHook_NoExistingHook() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("testContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = new ContextUtil(mockContext);
            // Act
            util.addOrReplaceShutdownHook(mockHook);
            // Assert
            // No removal should happen
            verify(mockRuntime, never()).removeShutdownHook(any(Thread.class));
            // Capture the thread that was stored/registered
            ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);
            verify(mockRuntime, times(1)).addShutdownHook(threadCaptor.capture());
            Thread registeredThread = threadCaptor.getValue();
            // Verify that the same thread instance was put into the context
            verify(mockContext, times(1)).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), same(registeredThread));
            // Verify thread name contains the expected pattern
            assertTrue(registeredThread.getName().contains("Logback shutdown hook [testContext]"), "Thread name should contain the context name");
        }
    }

    /**
     * When a shutdown‑hook thread is already present the method must remove the old
     * thread from the JVM runtime before registering the new one.
     */
    @Test
    void testAddOrReplaceShutdownHook_WithExistingHook() {
        // Arrange
        Thread oldThread = new Thread(() -> {
            /* no‑op */
        });
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(oldThread);
        when(mockContext.getName()).thenReturn("myContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = new ContextUtil(mockContext);
            // Act
            util.addOrReplaceShutdownHook(mockHook);
            // Assert
            // Old thread should be removed
            verify(mockRuntime, times(1)).removeShutdownHook(same(oldThread));
            // Capture the new thread
            ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);
            verify(mockRuntime, times(1)).addShutdownHook(threadCaptor.capture());
            Thread newThread = threadCaptor.getValue();
            // New thread must be stored in the context
            verify(mockContext, times(1)).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), same(newThread));
            // Verify thread name contains the expected context name
            assertTrue(newThread.getName().contains("Logback shutdown hook [myContext]"), "Thread name should contain the context name");
        }
    }

    /**
     * Runtime.removeShutdownHook throws {@link IllegalArgumentException}.
     * The exception must propagate and no new hook should be registered.
     */
    @Test
    void testRemoveShutdownHook_IllegalArgumentException() {
        // Arrange
        Thread oldThread = new Thread(() -> {
        });
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(oldThread);
        when(mockContext.getName()).thenReturn("Ctx");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            doThrow(new IllegalArgumentException("bad arg")).when(mockRuntime).removeShutdownHook(oldThread);
            ContextUtil util = createUtil();
            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("bad arg", ex.getMessage());
            // No further interactions after the exception
            verify(mockRuntime, never()).addShutdownHook(any(Thread.class));
            verify(mockContext, never()).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), any());
        }
    }

    /**
     * Verify that the thread name is built exactly as expected, even when the
     * context name contains spaces.
     */
    @Test
    void testThreadName_WithSpacesInContextName() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("Name With Spaces");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = createUtil();
            // Act
            util.addOrReplaceShutdownHook(mockHook);
            // Capture the thread that was registered
            ArgumentCaptor<Thread> captor = ArgumentCaptor.forClass(Thread.class);
            verify(mockRuntime).addShutdownHook(captor.capture());
            Thread thread = captor.getValue();
            assertEquals("Logback shutdown hook [Name With Spaces]", thread.getName(), "Thread name must match exactly the expected pattern");
        }
    }

    /**
     * Passing a {@code null} context should result in a {@link NullPointerException}
     * when the method tries to access {@code context.getObject(...)}.
     */
    @Test
    void testNullContext() {
        // Arrange
        ContextUtil util = new ContextUtil(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> util.addOrReplaceShutdownHook(mockHook));
    }

    /**
     * Passing a {@code null} {@link ShutdownHook} is allowed – the underlying
     * {@link Thread} constructor accepts a {@code null} {@code Runnable}.
     */
    @Test
    void testNullHook() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("NullHookContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = createUtil();
            // Act (null hook)
            util.addOrReplaceShutdownHook(null);
            // Assert
            ArgumentCaptor<Thread> captor = ArgumentCaptor.forClass(Thread.class);
            verify(mockRuntime).addShutdownHook(captor.capture());
            Thread thread = captor.getValue();
            assertEquals("Logback shutdown hook [NullHookContext]", thread.getName(), "Thread name must be correct even when hook is null");
        }
    }

    /**
     * Runtime.addShutdownHook throws {@link IllegalStateException}.
     * The exception propagates; the thread has already been stored in the context.
     */
    @Test
    void testAddShutdownHook_IllegalStateException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("IllegalStateContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            doThrow(new IllegalStateException("VM shutting down")).when(mockRuntime).addShutdownHook(any(Thread.class));
            ContextUtil util = createUtil();
            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("VM shutting down", ex.getMessage());
            // Verify that the thread was stored before the exception
            ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);
            verify(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), threadCaptor.capture());
            Thread storedThread = threadCaptor.getValue();
            // The same thread is the one we attempted to register
            verify(mockRuntime).addShutdownHook(same(storedThread));
        }
    }

    /**
     * Runtime.addShutdownHook throws {@link SecurityException}.
     * The exception propagates; the thread is already stored in the context.
     */
    @Test
    void testAddShutdownHook_SecurityException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("SecuredContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            doThrow(new SecurityException("not allowed")).when(mockRuntime).addShutdownHook(any(Thread.class));
            ContextUtil util = createUtil();
            // Act & Assert
            SecurityException ex = assertThrows(SecurityException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("not allowed", ex.getMessage());
            // Verify that putObject happened before the exception
            ArgumentCaptor<Thread> captor = ArgumentCaptor.forClass(Thread.class);
            verify(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), captor.capture());
            Thread storedThread = captor.getValue();
            verify(mockRuntime).addShutdownHook(same(storedThread));
        }
    }

    /**
     * The object stored under {@code CoreConstants.SHUTDOWN_HOOK_THREAD} is not a {@link Thread}.
     * A {@link ClassCastException} should be thrown and no new hook registered.
     */
    @Test
    void testContextContainsNonThreadObject() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn("I am not a thread");
        when(mockContext.getName()).thenReturn("BadObjectContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = createUtil();
            // Act & Assert
            assertThrows(ClassCastException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            // No interactions with runtime should have occurred
            verifyNoInteractions(mockRuntime);
            verify(mockContext, never()).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), any());
        }
    }

    /**
     * Runtime.removeShutdownHook throws {@link IllegalStateException}.
     * The exception propagates; no new hook is added and the context is untouched.
     */
    @Test
    void testRemoveShutdownHook_IllegalStateException() {
        // Arrange
        Thread oldThread = new Thread(() -> {
        });
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(oldThread);
        when(mockContext.getName()).thenReturn("StateExceptionContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            doThrow(new IllegalStateException("VM shutting down")).when(mockRuntime).removeShutdownHook(oldThread);
            ContextUtil util = createUtil();
            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("VM shutting down", ex.getMessage());
            // Verify that putObject was never called (method aborts before that line)
            verify(mockContext, never()).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), any());
            verify(mockRuntime, never()).addShutdownHook(any(Thread.class));
        }
    }

    /**
     * Runtime.addShutdownHook throws {@link IllegalArgumentException}.
     * The exception propagates; the thread has already been stored in the context.
     */
    @Test
    void testAddShutdownHook_IllegalArgumentException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("AddIllegalArgContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            doThrow(new IllegalArgumentException("bad thread")).when(mockRuntime).addShutdownHook(any(Thread.class));
            ContextUtil util = createUtil();
            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("bad thread", ex.getMessage());
            // Verify that the thread was stored before the exception
            ArgumentCaptor<Thread> captor = ArgumentCaptor.forClass(Thread.class);
            verify(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), captor.capture());
            Thread storedThread = captor.getValue();
            verify(mockRuntime).addShutdownHook(same(storedThread));
        }
    }

    /**
     * Simulate a {@link SecurityException} thrown during {@link Thread} construction.
     * This is achieved by installing a {@link SecurityManager} that denies thread
     * creation. The exception should propagate and no context or runtime interaction
     * should happen.
     */
    @Test
    void testThreadConstruction_SecurityException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("SecuredThreadContext");
        // Install a SecurityManager that throws SecurityException for thread creation
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except thread creation
                if ("modifyThread".equals(perm.getName())) {
                    throw new SecurityException("Thread creation denied");
                }
            }
        });
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = createUtil();
            // Act & Assert
            SecurityException ex = assertThrows(SecurityException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("Thread creation denied", ex.getMessage());
            // No interactions with context or runtime should have occurred
            verifyNoInteractions(mockContext);
            verifyNoInteractions(mockRuntime);
        } finally {
            // Restore original security manager
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * Context.putObject throws a {@link RuntimeException}. The exception should
     * propagate after the hook has been registered with the JVM runtime.
     */
    @Test
    void testContextPutObject_RuntimeException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn("BadPutContext");
        doThrow(new RuntimeException("boom")).when(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), any(Thread.class));
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = createUtil();
            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("boom", ex.getMessage());
            // Verify that addShutdownHook was called before the exception
            verify(mockRuntime).addShutdownHook(any(Thread.class));
        }
    }

    /**
     * Context.getObject throws a {@link RuntimeException}. The method should
     * abort immediately and propagate the exception; no further interactions
     * with the runtime should happen.
     */
    @Test
    void testContextGetObject_RuntimeException() {
        // Arrange
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenThrow(new RuntimeException("getObject failed"));
        when(mockContext.getName()).thenReturn("BadGetContext");
        try (MockedStatic<Runtime> runtimeStatic = mockStatic(Runtime.class)) {
            runtimeStatic.when(Runtime::getRuntime).thenReturn(mockRuntime);
            ContextUtil util = createUtil();
            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> util.addOrReplaceShutdownHook(mockHook));
            assertEquals("getObject failed", ex.getMessage());
            // No interaction with runtime after the failure
            verifyNoInteractions(mockRuntime);
            verify(mockContext, never()).putObject(anyString(), any());
        }
    }
}