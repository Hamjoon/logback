package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_end_Test {

    // Class under test
    private NewRuleAction action;

    // Dependencies required to build SaxEventInterpretationContext
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    // The interpretation context that will be passed to the `end` method
    private SaxEventInterpretationContext ec;

    /* --------------------------------------------------------------
     *  Helper holder class for parameterised tests
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final SaxEventInterpretationContext ec;

        final String n;

        ArgumentsHolder(SaxEventInterpretationContext ec, String n) {
            this.ec = ec;
            this.n = n;
        }

        @Override
        public String toString() {
            return "ArgumentsHolder{ec=" + (ec == null ? "null" : "mock") + ", n='" + n + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension, but explicit init is safe)
        // MockitoAnnotations.openMocks(this); // not needed with @ExtendWith
        // Create the Action instance under test
        action = new NewRuleAction();
        // Build a normal (non‑throwing) SaxEventInterpretationContext using the mocked dependencies
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mocks to avoid interaction leakage between tests
        reset(mockContext, mockInterpreter);
    }

    /**
     * Normal execution scenarios – all combinations of null / non‑null arguments.
     */
    private static Stream<ArgumentsHolder> normalExecutionProvider() {
        return Stream.of(new ArgumentsHolder(new SaxEventInterpretationContext(null, null), "ruleName"), new ArgumentsHolder(null, "ruleName"), new ArgumentsHolder(new SaxEventInterpretationContext(null, null), null), new ArgumentsHolder(null, null));
    }

    /**
     * Scenarios where the inError flag is already true.
     */
    private static Stream<ArgumentsHolder> inErrorTrueProvider() {
        return Stream.of(new ArgumentsHolder(new SaxEventInterpretationContext(null, null), "any"));
    }

    /**
     * Scenarios with a context that throws on any method call.
     */
    private static Stream<ArgumentsHolder> throwingContextProvider() {
        SaxEventInterpretationContext throwingEc = mock(SaxEventInterpretationContext.class, invocation -> {
            throw new RuntimeException("Unexpected call");
        });
        return Stream.of(new ArgumentsHolder(throwingEc, "anyRule"));
    }

    /**
     * Idempotent calls – false flag.
     */
    private static Stream<ArgumentsHolder> idempotentFalseProvider() {
        return Stream.of(new ArgumentsHolder(new SaxEventInterpretationContext(null, null), "rule1"));
    }

    /**
     * Idempotent calls – true flag.
     */
    private static Stream<ArgumentsHolder> idempotentTrueProvider() {
        return Stream.of(new ArgumentsHolder(new SaxEventInterpretationContext(null, null), "rule2"));
    }

    /**
     * Empty / whitespace rule names.
     */
    private static Stream<ArgumentsHolder> emptyOrWhitespaceNameProvider() {
        return Stream.of(new ArgumentsHolder(new SaxEventInterpretationContext(null, null), ""), new ArgumentsHolder(new SaxEventInterpretationContext(null, null), "   "));
    }

    /**
     * Very long rule name.
     */
    private static Stream<ArgumentsHolder> longNameProvider() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) sb.append('a');
        return Stream.of(new ArgumentsHolder(new SaxEventInterpretationContext(null, null), sb.toString()));
    }

    @Test
    @DisplayName("end() should complete without throwing and leave inError flag unchanged")
    void testEndDoesNotThrow() {
        // Given – the context and action are prepared in @BeforeEach
        // When – invoke the method under test
        assertDoesNotThrow(() -> action.end(ec, "someElementName"));
        // Then – the internal error flag should remain false (default value)
        // Since `inError` is package‑private, we can only verify its effect indirectly.
        // The contract of `end` in the current implementation is a no‑op, so we assert
        // that the method call completed successfully.
        // Additional behavior can be verified here once the implementation changes.
    }

    @ParameterizedTest(name = "[{index}] ec={0}, n={1}")
    @MethodSource("normalExecutionProvider")
    @DisplayName("Normal execution without side‑effects")
    void testNormalExecution(ArgumentsHolder args) {
        // Arrange
        SaxEventInterpretationContext context = args.ec;
        String name = args.n;
        // Act & Assert
        assertDoesNotThrow(() -> action.end(context, name));
        // The inError flag should stay false (default)
        assertFalse(action.inError, "inError flag must remain false after normal execution");
    }

    @ParameterizedTest(name = "[{index}] ec={0}, n={1}")
    @MethodSource("inErrorTrueProvider")
    @DisplayName("State preservation when inError is true")
    void testInErrorPreservedWhenTrue(ArgumentsHolder args) {
        // Arrange
        // set flag to true before call
        action.inError = true;
        SaxEventInterpretationContext context = args.ec;
        String name = args.n;
        // Act
        assertDoesNotThrow(() -> action.end(context, name));
        // Assert
        assertTrue(action.inError, "inError flag must stay true after end() call");
    }

    @ParameterizedTest(name = "[{index}] ec={0}, n={1}")
    @MethodSource("throwingContextProvider")
    @DisplayName("No interaction with SaxEventInterpretationContext")
    void testNoInteractionWithContext(ArgumentsHolder args) {
        // Arrange
        SaxEventInterpretationContext throwingEc = args.ec;
        String name = args.n;
        // Act & Assert – should not throw despite the context throwing on any call
        assertDoesNotThrow(() -> action.end(throwingEc, name));
        // Verify that no method on the context was invoked
        verifyNoInteractions(throwingEc);
    }

    @Test
    @DisplayName("Idempotent calls preserve inError flag (false)")
    void testIdempotentCallsFlagFalse() {
        // Arrange
        SaxEventInterpretationContext context = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        String name = "rule1";
        // First call
        assertDoesNotThrow(() -> action.end(context, name));
        assertFalse(action.inError, "inError should stay false after first call");
        // Second call
        assertDoesNotThrow(() -> action.end(context, name));
        assertFalse(action.inError, "inError should stay false after second call");
    }

    @Test
    @DisplayName("Idempotent calls preserve inError flag (true)")
    void testIdempotentCallsFlagTrue() {
        // Arrange
        // pre‑set to true
        action.inError = true;
        SaxEventInterpretationContext context = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        String name = "rule2";
        // First call
        assertDoesNotThrow(() -> action.end(context, name));
        assertTrue(action.inError, "inError should stay true after first call");
        // Second call
        assertDoesNotThrow(() -> action.end(context, name));
        assertTrue(action.inError, "inError should stay true after second call");
    }

    @ParameterizedTest(name = "[{index}] n=''{1}''")
    @MethodSource("emptyOrWhitespaceNameProvider")
    @DisplayName("Handling of empty and whitespace rule names")
    void testEmptyOrWhitespaceNames(ArgumentsHolder args) {
        // Arrange
        SaxEventInterpretationContext context = args.ec;
        String name = args.n;
        // Act & Assert
        assertDoesNotThrow(() -> action.end(context, name));
        assertFalse(action.inError, "inError must remain false for empty/whitespace names");
    }

    @ParameterizedTest(name = "[{index}] long name length={1.length()}")
    @MethodSource("longNameProvider")
    @DisplayName("Handling of unusually long rule names")
    void testLongRuleName(ArgumentsHolder args) {
        // Arrange
        SaxEventInterpretationContext context = args.ec;
        String name = args.n;
        // Act & Assert
        assertDoesNotThrow(() -> action.end(context, name));
        assertFalse(action.inError, "inError must remain false for long rule names");
    }

    @Test
    @DisplayName("Concurrent invocation safety")
    void testConcurrentInvocations() throws InterruptedException, ExecutionException {
        // Arrange
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> task = () -> {
            // ensure all threads start at the same time
            startLatch.await();
            action.end(ec, "concurrentRule");
            return null;
        };
        // Submit tasks
        var futures = new java.util.ArrayList<Future<Void>>(threadCount);
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(task));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion and verify no exception
        for (Future<Void> f : futures) {
            // will re‑throw any exception from the task
            f.get();
        }
        // Shutdown executor
        executor.shutdownNow();
        // The flag must still be false (default) because no thread changes it
        assertFalse(action.inError, "inError must remain false after concurrent calls");
    }
}
