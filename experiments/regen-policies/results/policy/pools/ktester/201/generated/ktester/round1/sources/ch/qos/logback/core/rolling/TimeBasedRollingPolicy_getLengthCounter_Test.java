package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getLengthCounter_Test {

    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy;

    @Mock
    private LengthCounter mockLengthCounter;

    private TimeBasedRollingPolicy<Object> rollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked naming policy
        rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        reset(mockNamingPolicy, mockLengthCounter);
    }

    @Test
    void getLengthCounter_delegatesToTimeBasedFileNamingAndTriggeringPolicy() {
        // given
        when(mockNamingPolicy.getLengthCounter()).thenReturn(mockLengthCounter);
        // when
        LengthCounter result = rollingPolicy.getLengthCounter();
        // then
        assertSame(mockLengthCounter, result, "The LengthCounter returned should be the one supplied by the naming policy");
        verify(mockNamingPolicy, times(1)).getLengthCounter();
    }

    @Test
    void getLengthCounter_whenPolicyIsNull_throwsNullPointerException() {
        // given
        // Create a policy instance without setting the naming policy
        TimeBasedRollingPolicy<Object> policyWithoutNaming = new TimeBasedRollingPolicy<>();
        // when / then
        assertThrows(NullPointerException.class, policyWithoutNaming::getLengthCounter, "Calling getLengthCounter() without a naming policy should throw NPE");
    }

    @Test
    @DisplayName("Edge case - policy returns null LengthCounter")
    void getLengthCounter_policyReturnsNull_returnsNull() {
        // given
        when(mockNamingPolicy.getLengthCounter()).thenReturn(null);
        // when
        LengthCounter result = rollingPolicy.getLengthCounter();
        // then
        assertNull(result, "When the naming policy returns null, getLengthCounter() should propagate null");
        verify(mockNamingPolicy, times(1)).getLengthCounter();
    }

    @Test
    @DisplayName("Idempotent behavior - repeated calls return same LengthCounter")
    void getLengthCounter_multipleCalls_returnSameInstance() {
        // given
        when(mockNamingPolicy.getLengthCounter()).thenReturn(mockLengthCounter);
        // when
        LengthCounter first = rollingPolicy.getLengthCounter();
        LengthCounter second = rollingPolicy.getLengthCounter();
        // then
        assertSame(first, second, "Multiple invocations must return the identical LengthCounter instance");
        verify(mockNamingPolicy, times(2)).getLengthCounter();
    }

    @Test
    @DisplayName("Dynamic policy change - getLengthCounter reflects updated policy")
    void getLengthCounter_afterPolicyChange_reflectsNewPolicy() {
        // given: first policy returns counterA
        LengthCounter counterA = mock(LengthCounter.class);
        LengthCounter counterB = mock(LengthCounter.class);
        when(mockNamingPolicy.getLengthCounter()).thenReturn(counterA);
        // when: first call
        LengthCounter first = rollingPolicy.getLengthCounter();
        // replace the naming policy with a second mock
        TimeBasedFileNamingAndTriggeringPolicy<Object> secondPolicy = mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        when(secondPolicy.getLengthCounter()).thenReturn(counterB);
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(secondPolicy);
        // when: second call
        LengthCounter second = rollingPolicy.getLengthCounter();
        // then
        assertSame(counterA, first, "First call should return counter from the initial policy");
        assertSame(counterB, second, "After changing the policy, getLengthCounter() must return the new counter");
    }

    @Test
    @DisplayName("Exception propagation - policy throws RuntimeException")
    void getLengthCounter_policyThrowsRuntimeException_propagates() {
        // given
        RuntimeException runtimeEx = new RuntimeException("policy failure");
        when(mockNamingPolicy.getLengthCounter()).thenThrow(runtimeEx);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, rollingPolicy::getLengthCounter, "RuntimeException from the naming policy must propagate unchanged");
        assertSame(runtimeEx, thrown, "The propagated exception instance should be identical");
    }

//     @Test
//     @DisplayName("Invocation count - verify delegation occurs each call (spy)")
//     void getLengthCounter_spyPolicy_verifiesInvocationCount() {
//         // given: a real (but minimal) implementation of the policy
//         TimeBasedFileNamingAndTriggeringPolicy<Object> realPolicy = new TimeBasedFileNamingAndTriggeringPolicy<>() {
// 
//             @Override
//             public LengthCounter getLengthCounter() {
//                 return mockLengthCounter;
//             }
// 
//             @Override
//             public void setCurrentTime(long now) {
//                 // No‑op for the purposes of this test.
//             }
// 
//             // The abstract method that must be supplied for compilation.
//             @Override
//             public long getCurrentTime() {
//                 // Simple deterministic implementation for the test.
//                 return System.currentTimeMillis();
//             }
//         };
//         TimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(realPolicy);
//         rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(spyPolicy);
//         // when: invoke twice
//         LengthCounter first = rollingPolicy.getLengthCounter();
//         LengthCounter second = rollingPolicy.getLengthCounter();
//         // then
//         assertSame(mockLengthCounter, first);
//         assertSame(mockLengthCounter, second);
//         verify(spyPolicy, times(2)).getLengthCounter();
//     }

    @Test
    @DisplayName("Thread safety - concurrent calls return same instance without errors")
    void getLengthCounter_concurrentCalls_returnSameInstance() throws Exception {
        // given
        when(mockNamingPolicy.getLengthCounter()).thenReturn(mockLengthCounter);
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<LengthCounter>> futures = new ArrayList<>();
        // when: submit concurrent tasks
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> rollingPolicy.getLengthCounter()));
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // then: all results must be the same instance and no exception should have been thrown
        for (Future<LengthCounter> f : futures) {
            assertSame(mockLengthCounter, f.get(), "All concurrent invocations must return the identical LengthCounter instance");
        }
        verify(mockNamingPolicy, times(threadCount)).getLengthCounter();
    }

    @Test
    @DisplayName("Exception propagation - policy throws NullPointerException")
    void getLengthCounter_policyThrowsNullPointerException_propagates() {
        // given
        NullPointerException npe = new NullPointerException("explicit NPE");
        when(mockNamingPolicy.getLengthCounter()).thenThrow(npe);
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, rollingPolicy::getLengthCounter, "Explicit NullPointerException must propagate unchanged");
        assertSame(npe, thrown, "The propagated NPE instance should be identical");
    }
}