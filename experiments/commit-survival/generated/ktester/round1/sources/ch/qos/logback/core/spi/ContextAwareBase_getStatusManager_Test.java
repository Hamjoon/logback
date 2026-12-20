// import ch.qos.logback.core.BasicContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockitoAnnotations;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getStatusManager_Test {

    /**
     * Instance under test
     */
//     private ContextAwareBase contextAwareBase;

    /**
     * Mocked Context that will be injected into the instance
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked StatusManager returned by the mocked Context
     */
    @Mock
    private StatusManager mockStatusManager;

    /**
     * Holds the auto‑closeable mock initialization (for @Mock fields)
     */
    private AutoCloseable mocks;

//     class TestableContextAwareBase extends ContextAwareBase {

//         @Override
//         public StatusManager getStatusManager() {
//             // Signal that we have passed the null‑check.
//             readyLatch.countDown();
//             try {
//                 // Wait until the other thread clears the context.
//                 goLatch.await();
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             }
//             // Now delegate to the original implementation.
//             return super.getStatusManager();
//         }
    }

//     class TestableContextAwareBase extends ContextAwareBase {

        @Override
        public StatusManager getStatusManager() {
            // Signal that we have passed the null‑check.
            readyLatch.countDown();
            try {
                // Wait until the other thread clears the context.
                goLatch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // Now delegate to the original implementation.
            return super.getStatusManager();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh instance for each test
//         contextAwareBase = new ContextAwareBase();
        // By default, the context is null – tests can explicitly set it.
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock interactions and close the mock session.
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void getStatusManager_returnsNullWhenContextIsNull() {
        // GIVEN: a ContextAwareBase whose context has not been set (null)
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNull(result, "Expected null StatusManager when context is null");
    }

    @Test
    void getStatusManager_delegatesToContextWhenContextIsPresent() {
        // GIVEN
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNotNull(result, "Expected a non‑null StatusManager when context is set");
        assertSame(mockStatusManager, result, "Expected the StatusManager returned by the context to be propagated");
        // Verify that the delegation actually happened
        verify(mockContext, times(1)).getStatusManager();
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void getStatusManager_returnsNullWhenContextReturnsNull() {
        // GIVEN: a non‑null Context that returns null from getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager result = contextAwareBase.getStatusManager();
        // THEN
        assertNull(result, "Expected null when the delegated Context returns null");
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_reflectsContextChange() {
        // GIVEN: first context
        Context firstContext = mock(Context.class);
        StatusManager sm1 = mock(StatusManager.class);
        when(firstContext.getStatusManager()).thenReturn(sm1);
        contextAwareBase.setContext(firstContext);
        // WHEN: first call
        StatusManager firstResult = contextAwareBase.getStatusManager();
        // THEN
        assertSame(sm1, firstResult, "First call should return the first Context's StatusManager");
        // GIVEN: second context
        Context secondContext = mock(Context.class);
        StatusManager sm2 = mock(StatusManager.class);
        when(secondContext.getStatusManager()).thenReturn(sm2);
        contextAwareBase.setContext(secondContext);
        // WHEN: second call
        StatusManager secondResult = contextAwareBase.getStatusManager();
        // THEN
        assertSame(sm2, secondResult, "After context replacement, the new StatusManager must be returned");
        verify(firstContext, times(1)).getStatusManager();
        verify(secondContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_propagatesRuntimeExceptionFromContext() {
        // GIVEN: a Context that throws RuntimeException on getStatusManager()
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("boom"));
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextAwareBase.getStatusManager(), "Expected the RuntimeException to propagate unchanged");
        assertEquals("boom", ex.getMessage());
        verify(mockContext, times(1)).getStatusManager();
    }

    @Test
    void getStatusManager_returnsDifferentInstancesOnEachCall() {
        // GIVEN: a Context that returns a new mock StatusManager each time
        when(mockContext.getStatusManager()).thenAnswer(invocation -> mock(StatusManager.class));
        contextAwareBase.setContext(mockContext);
        // WHEN
        StatusManager first = contextAwareBase.getStatusManager();
        StatusManager second = contextAwareBase.getStatusManager();
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call should return a distinct StatusManager instance");
        verify(mockContext, times(2)).getStatusManager();
    }

//     @Test
//     void getStatusManager_worksWithRealBasicContext() {
//         // GIVEN: a real BasicContext (the default implementation used by Logback)
//         BasicContext realContext = new BasicContext();
//         contextAwareBase.setContext(realContext);
//         // WHEN
//         StatusManager result = contextAwareBase.getStatusManager();
//         // THEN
//         assertNotNull(result, "Real Context should provide a non‑null StatusManager");
//         assertSame(realContext.getStatusManager(), result, "The returned StatusManager must be the one owned by the real Context");
//     }

    @Test
    void getStatusManager_multipleSequentialCallsReturnSameInstance() {
        // GIVEN: a Context that always returns the same mock StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
        // WHEN / THEN: call several times and assert identity
        for (int i = 0; i < 5; i++) {
            StatusManager result = contextAwareBase.getStatusManager();
            assertSame(mockStatusManager, result, "All sequential calls must return the identical StatusManager instance");
        }
        verify(mockContext, times(5)).getStatusManager();
    }

    /**
     * Simulates a race condition where another thread clears the {@code context}
     * field after the null‑check but before the delegation call.
     *
     * <p>We achieve this by subclassing {@link ContextAwareBase} and inserting a
     * {@link CountDownLatch} that pauses execution right after the null‑check.
     * While the main thread is waiting, a second thread sets the internal
     * {@code context} field to {@code null}. When the latch is released the
     * overridden method proceeds to call {@code super.getStatusManager()},
     * which now sees a {@code null} reference and throws {@link NullPointerException}.</p>
     */
//     @Test
//     void getStatusManager_concurrentContextNullificationThrowsNPE() throws Exception {
//         // Latches that let us control the exact moment after the null‑check.
//         CountDownLatch readyLatch = new CountDownLatch(1);
//         CountDownLatch goLatch = new CountDownLatch(1);
//         // Subclass that hooks into the method execution.
//         class TestableContextAwareBase extends ContextAwareBase {
// 
//             @Override
//             public StatusManager getStatusManager() {
//                 // Signal that we have passed the null‑check.
//                 readyLatch.countDown();
//                 try {
//                     // Wait until the other thread clears the context.
//                     goLatch.await();
//                 } catch (InterruptedException e) {
//                     Thread.currentThread().interrupt();
//                 }
//                 // Now delegate to the original implementation.
//                 return super.getStatusManager();
//             }
//         }
//         TestableContextAwareBase testInstance = new TestableContextAwareBase();
//         // Set a valid context first.
//         testInstance.setContext(mockContext);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         // Thread that will nullify the context after the null‑check.
//         Thread modifier = new Thread(() -> {
//             try {
//                 // Wait until the main thread signals it is ready.
//                 readyLatch.await();
//                 // Nullify the context field via reflection.
//                 Field ctxField = ContextAwareBase.class.getDeclaredField("context");
//                 ctxField.setAccessible(true);
//                 ctxField.set(testInstance, null);
//                 // Allow the main thread to continue.
//                 goLatch.countDown();
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         });
//         modifier.start();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, testInstance::getStatusManager, "A concurrent nullification of the context should result in NPE");
//         // Cleanup
//         modifier.join();
//     }
}