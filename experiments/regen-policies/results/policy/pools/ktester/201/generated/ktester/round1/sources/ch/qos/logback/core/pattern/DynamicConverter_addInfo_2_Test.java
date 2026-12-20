package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- added import
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addInfo_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock that will replace the real ContextAwareBase
    mockCab;

    /**
     * Concrete implementation used for testing the abstract class.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // Not needed for these tests
            return null;
        }
    }

    /* --------------------------------------------------------------
     * Helper holder for method‑source arguments (makes the signature clearer).
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String msg;

        final Throwable ex;

        ArgumentsHolder(String msg, Throwable ex) {
            this.msg = msg;
            this.ex = ex;
        }

        @Override
        public String toString() {
            return "msg=" + (msg == null ? "null" : "\"" + msg + "\"") + ", ex=" + (ex == null ? "null" : ex.getClass().getSimpleName());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mock.
        converter = new TestDynamicConverter();
        // `cab` has package‑private visibility, so we can assign it directly.
        converter.cab = mockCab;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        // MockitoExtension already resets @Mock fields, but we clear the reference as good practice.
        converter = null;
    }

    /* --------------------------------------------------------------
     * Parameterised delegation tests (group: "addInfo(String, Throwable) delegation tests")
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> delegationArguments() {
        return Stream.of(// non‑null message, non‑null throwable
        new ArgumentsHolder("Test message", new IllegalArgumentException("illegal")), // non‑null message, null throwable
        new ArgumentsHolder("Only message", null), // null message, non‑null throwable
        new ArgumentsHolder(null, new RuntimeException("runtime")), // both null
        new ArgumentsHolder(null, null));
    }

    /* --------------------------------------------------------------
     * Parameterised edge‑case tests (group: "addInfo(String, Throwable) edge case delegations")
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> edgeCaseArguments() {
        return Stream.of(// empty string, non‑null throwable
        new ArgumentsHolder("", new IllegalStateException("state")), // very long message (10 000 chars), non‑null throwable
        new ArgumentsHolder("a".repeat(10_000), new RuntimeException("big")), // Unicode + newline, null throwable
        new ArgumentsHolder("Unicode \u2603 and newline\nend", null), // throwable with null message
        new ArgumentsHolder("Message with cause‑less exception", new Exception()), // chained exception
        new ArgumentsHolder("Chained exception", new Exception("top", new IllegalArgumentException("root cause"))));
    }

    @Test
    void addInfo_delegatesToContextAwareBase() {
        // given
        String message = "sample info message";
        Throwable throwable = new IllegalStateException("sample exception");
        // when
        converter.addInfo(message, throwable);
        // then
        verify(mockCab).addInfo(message, throwable);
    }

    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("delegationArguments")
    void addInfo_delegatesCorrectly(ArgumentsHolder args) {
        // when
        converter.addInfo(args.msg, args.ex);
        // then – verify exactly one delegation with the same arguments
        verify(mockCab, times(1)).addInfo(args.msg, args.ex);
        verifyNoMoreInteractions(mockCab);
    }

    @ParameterizedTest(name = "[{index}] msg length={0.length()}, ex={1}")
    @MethodSource("edgeCaseArguments")
    void addInfo_edgeCasesAreDelegated(ArgumentsHolder args) {
        // when
        converter.addInfo(args.msg, args.ex);
        // then
        verify(mockCab, times(1)).addInfo(args.msg, args.ex);
        verifyNoMoreInteractions(mockCab);
    }

    /* --------------------------------------------------------------
     * Sequential calls test – verifies order and exact number of delegations.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_twoSuccessiveCalls_areDelegatedInOrder() {
        // given
        String firstMsg = "first call";
        Throwable firstEx = new IllegalArgumentException("first");
        String secondMsg = "second call";
        Throwable secondEx = new IllegalArgumentException("second");
        // when
        converter.addInfo(firstMsg, firstEx);
        converter.addInfo(secondMsg, secondEx);
        // then – use InOrder to assert call sequence
        InOrder inOrder = inOrder(mockCab);
        inOrder.verify(mockCab).addInfo(firstMsg, firstEx);
        inOrder.verify(mockCab).addInfo(secondMsg, secondEx);
        verifyNoMoreInteractions(mockCab);
    }

    /* --------------------------------------------------------------
     * Concurrency test – ensures thread‑safety of the delegation logic.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_concurrentInvocations_areAllDelegated() throws Exception {
        final int threadCount = 10;
        final String msg = "concurrent";
        final Throwable ex = new IllegalStateException("thread");
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    converter.addInfo(msg, ex);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // release all threads
        startLatch.countDown();
        // wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // then – verify that addInfo was called exactly `threadCount` times with same args
        verify(mockCab, times(threadCount)).addInfo(msg, ex);
        verifyNoMoreInteractions(mockCab);
    }
}
