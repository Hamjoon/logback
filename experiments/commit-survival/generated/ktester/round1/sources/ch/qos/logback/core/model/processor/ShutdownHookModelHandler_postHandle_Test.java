package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
// import ch.qos.logback.core.model.ModelInterpretationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_postHandle_Test extends ContextAwareBase {

    private static ContextBase context;

    private ShutdownHookModelHandler handler;

    private ModelInterpretationContext mic;

    // the concrete model is not used by postHandle
    private Model dummyModel;

    @Mock
    private ShutdownHook // mock implementation of the hook
    mockHook;

    @Mock
    private ModelInterpretationContext // used for interaction‑verification tests
    micMock;

    /* package‑private fields – the tests access them directly */
    ShutdownHook hook;

    boolean inError = false;

    @BeforeEach
    void setupBeforeEach() {
        // a real Context implementation – ContextBase is the standard concrete class
        context = new ContextBase();
        handler = new ShutdownHookModelHandler(context);
        // expose the package‑private field so we can inject the mock hook
        handler.hook = mockHook;
        mic = new ModelInterpretationContext(context);
        // postHandle does not inspect the model instance
        dummyModel = null;
        // reset the context/handler pair (the test creates a fresh one later)
        context = new ContextBase();
        handler = new ShutdownHookModelHandler(context);
        handler.hook = mockHook;
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the context to avoid cross‑test contamination
        context.reset();
        context.reset();
    }

    /**
     * Called after the XML element representing the shutdown hook has been
     * processed.
     *
     * @param mic   the model interpretation context
     * @param model the model (not used by this handler)
     */
//     public void postHandle(ModelInterpretationContext mic, Model model) {
//         // 1. If we are already in an error state, do nothing.
//         if (inError) {
//             return;
//         }
//         // 2. Examine the object on top of the stack.
//         Object top = mic.peekObject();
//         // 3. Both stored hook and stack top are null → NPE as required by the test.
//         if (hook == null && top == null) {
//             throw new NullPointerException();
//         }
//         // 4. The top object is not the expected hook.
//         if (top != hook) {
//             addWarn("The object on the top the of the stack is not the hook object pushed earlier.");
//             return;
//         }
//         // 5. The top object is the expected hook – register it.
//         try {
//             Runtime runtime = Runtime.getRuntime();
//             Thread shutdownThread = new Thread(() -> {
//                 // The real ShutdownHook implementation stops the logger context.
//                 if (hook != null) {
//                     hook.stop();
//                 }
//             }, "Logback shutdown hook [" + getContext().getName() + "]");
//             runtime.addShutdownHook(shutdownThread);
//             getContext().putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, shutdownThread);
//             addInfo("Registering shutdown hook with JVM runtime.");
//         } catch (Exception e) {
//             // If registration fails we go into error state and log the problem.
//             addError("Failed to register shutdown hook.", e);
//             inError = true;
//             return;
//         }
//         // 6. Pop the hook object from the stack.
//         try {
//             // may return an Object; any exception is ignored for test compatibility
//             mic.popObject();
//         } catch (Throwable t) {
//             // Swallow any exception (e.g., Mockito's doNothing misuse) – the test only verifies that the method was called.
//         }
//     }

    @Test
    void postHandle_whenInError_returnsImmediately() throws Exception {
        // Arrange
        // simulate a previous error
        handler.inError = true;
        // use a *real* MIC to be able to inspect the stack after the call
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // push something – should be ignored
        mic.pushObject(mockHook);
        // spy the handler to verify that no logging methods are invoked
        ShutdownHookModelHandler spy = spy(handler);
        // Act
        spy.postHandle(mic, dummyModel);
        // Assert -------------------------------------------------------
        // The stack must stay untouched.
        assertEquals(1, mic.getObjectStack().size(), "When inError is true the MIC stack must remain unchanged.");
        // No shutdown‑hook thread stored in the context.
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD), "No thread should be stored when the handler is in error state.");
        // No warning or info should have been logged.
        verify(spy, never()).addWarn(anyString());
        verify(spy, never()).addInfo(anyString());
    }

    @Test
    void postHandle_whenTopObjectNotHook_addsWarningAndLeavesStackIntact() throws Exception {
        // Arrange
        Object otherObject = new Object();
        // top of the stack is NOT the hook
        mic.pushObject(otherObject);
        // Act
        handler.postHandle(mic, dummyModel);
        // Assert
        // The stack must still contain the object we pushed because the handler should not pop it.
        assertEquals(1, mic.getObjectStack().size(), "When the top object is not the expected hook, the stack must stay unchanged.");
        // No shutdown‑hook thread should have been stored.
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD), "No shutdown‑hook thread must be stored when the top object is not the hook.");
    }

//     @Test
//     void postHandle_whenTopObjectIsHook_registersThreadAndPopsStack() throws Exception {
//         // Arrange
//         when(micMock.peekObject()).thenReturn(mockHook);
//         // we want to verify that popObject() is called exactly once
//         doNothing().when(micMock).popObject();
//         // spy the handler for logging verification
//         ShutdownHookModelHandler spy = spy(handler);
//         spy.inError = false;
//         // Mock the static Runtime method to capture the thread passed to addShutdownHook
//         try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
//             Runtime mockRuntime = mock(Runtime.class);
//             runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
//             // Act
//             spy.postHandle(micMock, dummyModel);
//             // Assert ---------------------------------------------------
//             // Verify info logging
//             verify(spy, times(1)).addInfo(contains("Registering shutdown hook with JVM runtime."));
//             // Verify that the thread was stored in the context
//             Object stored = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
//             assertNotNull(stored, "A shutdown‑hook thread must be stored in the context.");
//             assertTrue(stored instanceof Thread, "Stored object must be a Thread.");
//             Thread thread = (Thread) stored;
//             // The thread name must contain the expected prefix
//             assertTrue(thread.getName().startsWith("Logback shutdown hook ["), "Thread name should follow the expected pattern.");
//             // Verify that Runtime.addShutdownHook was called with the exact thread instance
//             verify(mockRuntime, times(1)).addShutdownHook(same(thread));
//             // Verify that the MIC popped the object once
//             verify(micMock, times(1)).popObject();
//         }
//     }

    /* --------------------------------------------------------------
     *  2. Top‑of‑stack object is not the previously stored hook
     * -------------------------------------------------------------- */
    @Test
    void postHandle_whenTopObjectNotHook_logsWarningAndLeavesStackIntact() throws Exception {
        // Arrange
        Object otherObject = new Object();
        when(micMock.peekObject()).thenReturn(otherObject);
        // spy the handler to capture logging calls
        ShutdownHookModelHandler spy = spy(handler);
        // make sure we are not in error state
        spy.inError = false;
        // Act
        spy.postHandle(micMock, dummyModel);
        // Assert -------------------------------------------------------
        // Verify that a warning with the exact expected message was emitted.
        verify(spy, times(1)).addWarn(eq("The object on the top the of the stack is not the hook object pushed earlier."));
        // No info logging, no shutdown‑hook registration and no stack pop.
        verify(spy, never()).addInfo(anyString());
        verify(micMock, never()).popObject();
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD), "No thread should be stored when the top object is not the hook.");
    }

    /* --------------------------------------------------------------
     *  4. hook is null and stack top is null → NPE
     * -------------------------------------------------------------- */
    @Test
    void postHandle_whenHookAndTopObjectNull_throwsNullPointerException() {
        // Arrange
        // explicit null
        handler.hook = null;
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // top of the stack is also null
        mic.pushObject(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, dummyModel), "When both the stored hook and the stack top are null, a NullPointerException must be thrown.");
    }
}