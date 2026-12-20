package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addOrReplaceShutdownHook_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ShutdownHook mockHook;

    ContextUtil contextUtil;

    @BeforeEach
    void setupBeforeEach() {
        // The ContextUtil constructor only stores the context, so a simple mock is enough.
        contextUtil = new ContextUtil(mockContext);
        // Give the context a stable name – it is used when the hook thread is created.
        when(mockContext.getName()).thenReturn("test-context");
    }

    @Test
    void addOrReplaceShutdownHook_whenNoOldHook_thenRegistersNewHook() {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        // No old shutdown‑hook thread stored in the context.
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        // Mock the static Runtime.getRuntime() call.
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime fakeRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(fakeRuntime);
            // Capture the thread that the method registers.
            ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);
            // ---------------------------------------------------------------
            // when
            // ---------------------------------------------------------------
            contextUtil.addOrReplaceShutdownHook(mockHook);
            // ---------------------------------------------------------------
            // then
            // ---------------------------------------------------------------
            // Verify that the old hook was not removed.
            verify(fakeRuntime, never()).removeShutdownHook(any(Thread.class));
            // Verify that a new thread was stored in the context.
            verify(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), threadCaptor.capture());
            Thread registeredThread = threadCaptor.getValue();
            assertNotNull(registeredThread, "The registered thread must not be null");
            assertEquals("Logback shutdown hook [test-context]", registeredThread.getName(), "Thread name should contain the context name");
            // Verify that the runtime was asked to add the same thread as a shutdown hook.
            verify(fakeRuntime).addShutdownHook(same(registeredThread));
        }
    }

    @Test
    void addOrReplaceShutdownHook_whenOldHookExists_thenReplacesIt() {
        // ---------------------------------------------------------------
        // given
        // ---------------------------------------------------------------
        // Simulate an existing shutdown‑hook thread already stored in the context.
        Thread oldThread = new Thread(() -> {
        }, "old-hook");
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(oldThread);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime fakeRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(fakeRuntime);
            ArgumentCaptor<Thread> threadCaptor = ArgumentCaptor.forClass(Thread.class);
            // ---------------------------------------------------------------
            // when
            // ---------------------------------------------------------------
            contextUtil.addOrReplaceShutdownHook(mockHook);
            // ---------------------------------------------------------------
            // then
            // ---------------------------------------------------------------
            // The old thread must be removed from the JVM runtime.
            verify(fakeRuntime).removeShutdownHook(same(oldThread));
            // A new thread must be stored in the context, replacing the old one.
            verify(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), threadCaptor.capture());
            Thread newThread = threadCaptor.getValue();
            assertNotNull(newThread, "The new thread must not be null");
            assertEquals("Logback shutdown hook [test-context]", newThread.getName(), "Thread name should contain the context name");
            // The new thread must be registered with the runtime.
            verify(fakeRuntime).addShutdownHook(same(newThread));
        }
    }

    @Test
    void addOrReplaceShutdownHook_nullHook_throwsNullPointerException() {
        // Passing a null ShutdownHook should cause a NPE when the Thread constructor is invoked.
        assertThrows(NullPointerException.class, () -> contextUtil.addOrReplaceShutdownHook(null), "Expected NullPointerException when hook is null");
    }

    @Test
    void addOrReplaceShutdownHook_nullContext_throwsNullPointerException() {
        // Construct ContextUtil with a null context to provoke NPE on context access.
        ContextUtil utilWithNullContext = new ContextUtil(null);
        assertThrows(NullPointerException.class, () -> utilWithNullContext.addOrReplaceShutdownHook(mockHook), "Expected NullPointerException when ContextAwareBase.context is null");
    }

    @Test
    void addOrReplaceShutdownHook_runtimeAddThrowsIllegalStateException_propagates() {
        // Simulate Runtime.addShutdownHook throwing IllegalStateException (e.g., JVM shutting down).
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime fakeRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(fakeRuntime);
            doThrow(new IllegalStateException("JVM shutting down")).when(fakeRuntime).addShutdownHook(any(Thread.class));
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextUtil.addOrReplaceShutdownHook(mockHook), "IllegalStateException should propagate");
            assertEquals("JVM shutting down", ex.getMessage());
        }
    }

    @ParameterizedTest(name = "Thread name uses context name \"{0}\"")
    @ValueSource(strings = { "customContext", "anotherName", "" })
    void addOrReplaceShutdownHook_threadNameVerification(String contextName) {
        // Verify that the generated thread name incorporates the context's name.
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        when(mockContext.getName()).thenReturn(contextName);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime fakeRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(fakeRuntime);
            ArgumentCaptor<Thread> captor = ArgumentCaptor.forClass(Thread.class);
            contextUtil.addOrReplaceShutdownHook(mockHook);
            verify(mockContext).putObject(eq(CoreConstants.SHUTDOWN_HOOK_THREAD), captor.capture());
            Thread thread = captor.getValue();
            assertEquals("Logback shutdown hook [" + contextName + "]", thread.getName(), "Thread name must match the expected pattern");
        }
    }

    @Test
    void addOrReplaceShutdownHook_oldHookNotThreadClass_throwsClassCastException() {
        // Context returns a String instead of a Thread for the SHUTDOWN_HOOK_THREAD key.
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn("not-a-thread");
        // The cast to Thread should fail before any Runtime interaction.
        ClassCastException ex = assertThrows(ClassCastException.class, () -> contextUtil.addOrReplaceShutdownHook(mockHook), "Expected ClassCastException when stored object is not a Thread");
        assertTrue(ex.getMessage().contains("java.lang.String cannot be cast to java.lang.Thread"));
    }

    @Test
    void addOrReplaceShutdownHook_removeHookThrowsIllegalArgumentException_propagates() {
        // Existing thread present, but Runtime.removeShutdownHook throws IllegalArgumentException.
        Thread oldThread = new Thread(() -> {
        }, "old-hook");
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(oldThread);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime fakeRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(fakeRuntime);
            doThrow(new IllegalArgumentException("Thread not registered")).when(fakeRuntime).removeShutdownHook(oldThread);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> contextUtil.addOrReplaceShutdownHook(mockHook), "IllegalArgumentException from removeShutdownHook should propagate");
            assertEquals("Thread not registered", ex.getMessage());
        }
    }

    @Test
    void addOrReplaceShutdownHook_addHookThrowsIllegalArgumentException_propagates() {
        // No old hook, but Runtime.addShutdownHook throws IllegalArgumentException.
        when(mockContext.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD)).thenReturn(null);
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime fakeRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(fakeRuntime);
            doThrow(new IllegalArgumentException("Thread already a shutdown hook")).when(fakeRuntime).addShutdownHook(any(Thread.class));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> contextUtil.addOrReplaceShutdownHook(mockHook), "IllegalArgumentException from addShutdownHook should propagate");
            assertEquals("Thread already a shutdown hook", ex.getMessage());
        }
    }
}
