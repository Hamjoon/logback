package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getParentsRawFileProperty_Test {

    private TestRollingPolicy rollingPolicy;

    @Mock
    private FileAppender<?> parentAppenderMock;

    /**
     * A concrete subclass of the abstract {@link RollingPolicyBase} used for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // Minimal implementation required to make the class concrete.
        @Override
        public String getActiveFileName() {
            // This test does not depend on the active file name, so we return null.
            return null;
        }

        @Override
        public void rollover() throws RolloverFailure {
            // No‑op for the purpose of the unit tests.
        }
    }

    /**
     * Custom unchecked exception used in one of the propagation scenarios.
     */
    static class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked parent.
        rollingPolicy = new TestRollingPolicy();
        rollingPolicy.setParent(parentAppenderMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        rollingPolicy = null;
    }

    private static Stream<Arguments> normalReturnValues() {
        // non‑null string
        String normal = "logfile.log";
        // empty string
        String empty = "";
        // whitespace only
        String whitespace = "   \t\n";
        // large payload (10 000 'a')
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) sb.append('a');
        String large = sb.toString();
        // special Unicode & control characters
        String special = "log_µß∂\u0000\r\n";
        return Stream.of(Arguments.of(normal, normal), Arguments.of(empty, empty), Arguments.of(null, null), Arguments.of(whitespace, whitespace), Arguments.of(large, large), Arguments.of(special, special));
    }

    private static Stream<Arguments> exceptionThrowingScenarios() {
        return Stream.of(Arguments.of(new IllegalStateException("illegal state")), Arguments.of(new NullPointerException("null pointer")), Arguments.of(new AssertionError("assertion error")), Arguments.of(new CustomRuntimeException("custom unchecked")));
    }

    @Test
    void getParentsRawFileProperty_delegatesToParentRawFileProperty() {
        // GIVEN
        String expectedRawFile = "/var/log/app.log";
        when(parentAppenderMock.rawFileProperty()).thenReturn(expectedRawFile);
        // WHEN
        String actualRawFile = rollingPolicy.getParentsRawFileProperty();
        // THEN
        assertEquals(expectedRawFile, actualRawFile, "The returned raw file property should match the value provided by the parent appender.");
        // Verify that the delegation really happened.
        verify(parentAppenderMock, times(1)).rawFileProperty();
    }

    @Test
    void getParentsRawFileProperty_whenParentIsNull_throwsNullPointerException() {
        // GIVEN
        rollingPolicy.setParent(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> rollingPolicy.getParentsRawFileProperty(), "Calling getParentsRawFileProperty() with a null parent should throw NPE.");
    }

    @ParameterizedTest(name = "{index} ⇒ parent returns [{0}]")
    @MethodSource("normalReturnValues")
    void getParentsRawFileProperty_returnsParentValue(String parentReturn, String expected) {
        // GIVEN
        when(parentAppenderMock.rawFileProperty()).thenReturn(parentReturn);
        // WHEN
        String actual = rollingPolicy.getParentsRawFileProperty();
        // THEN
        assertEquals(expected, actual, "The method should return exactly the value provided by the parent appender.");
        verify(parentAppenderMock, times(1)).rawFileProperty();
    }

    @ParameterizedTest(name = "{index} ⇒ parent throws {0}")
    @MethodSource("exceptionThrowingScenarios")
    void getParentsRawFileProperty_propagatesUncheckedExceptions(RuntimeException exception) {
        // GIVEN
        when(parentAppenderMock.rawFileProperty()).thenThrow(exception);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(exception.getClass(), () -> rollingPolicy.getParentsRawFileProperty(), "The method must propagate the unchecked exception thrown by the parent.");
        assertSame(exception, thrown, "The exact exception instance should be propagated.");
    }

    @Test
    void getParentsRawFileProperty_returnsDifferentValuesOnSuccessiveCalls() {
        // GIVEN: first call -> "firstValue", second call -> "secondValue"
        when(parentAppenderMock.rawFileProperty()).thenReturn("firstValue").thenReturn("secondValue");
        // WHEN
        String first = rollingPolicy.getParentsRawFileProperty();
        String second = rollingPolicy.getParentsRawFileProperty();
        // THEN
        assertEquals("firstValue", first, "First invocation should return the first configured value.");
        assertEquals("secondValue", second, "Second invocation should return the second configured value.");
        verify(parentAppenderMock, times(2)).rawFileProperty();
    }

    @Test
    void getParentsRawFileProperty_usesCurrentParentAfterReplacement() {
        // GIVEN: first mock returns "oldParentValue"
        FileAppender<?> firstMock = mock(FileAppender.class);
        when(firstMock.rawFileProperty()).thenReturn("oldParentValue");
        // second mock returns "newParentValue"
        FileAppender<?> secondMock = mock(FileAppender.class);
        when(secondMock.rawFileProperty()).thenReturn("newParentValue");
        // Set first parent, optionally call once
        rollingPolicy.setParent(firstMock);
        assertEquals("oldParentValue", rollingPolicy.getParentsRawFileProperty(), "Initial call should use the first parent.");
        // Replace parent
        rollingPolicy.setParent(secondMock);
        // WHEN
        String afterReplacement = rollingPolicy.getParentsRawFileProperty();
        // THEN
        assertEquals("newParentValue", afterReplacement, "After replacement the method must delegate to the new parent.");
        verify(firstMock, times(1)).rawFileProperty();
        verify(secondMock, times(1)).rawFileProperty();
    }

    @Test
    void getParentsRawFileProperty_isThreadSafeUnderConcurrentAccess() throws Exception {
        // GIVEN
        String concurrentValue = "concurrentValue";
        when(parentAppenderMock.rawFileProperty()).thenReturn(concurrentValue);
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        // Create tasks that wait on startLatch, then invoke the method.
        for (int i = 0; i < threadCount; i++) {
            Callable<String> task = () -> {
                readyLatch.countDown();
                startLatch.await();
                return rollingPolicy.getParentsRawFileProperty();
            };
            futures.add(executor.submit(task));
        }
        // Ensure all threads are ready
        assertTrue(readyLatch.await(5, TimeUnit.SECONDS), "All threads should be ready.");
        // Release them simultaneously
        startLatch.countDown();
        // Collect results
        for (Future<String> f : futures) {
            assertEquals(concurrentValue, f.get(5, TimeUnit.SECONDS), "All concurrent invocations must return the same value.");
        }
        executor.shutdownNow();
        verify(parentAppenderMock, times(threadCount)).rawFileProperty();
    }

    @Test
    void getParentsRawFileProperty_secondCallThrowsAfterFirstSucceeds() {
        // GIVEN: first call returns "first", second call throws IllegalStateException
        when(parentAppenderMock.rawFileProperty()).thenReturn("first").thenThrow(new IllegalStateException("second call failure"));
        // WHEN – first call succeeds
        String first = rollingPolicy.getParentsRawFileProperty();
        assertEquals("first", first, "First call should return the configured value.");
        // WHEN – second call propagates the exception
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> rollingPolicy.getParentsRawFileProperty(), "Second invocation should propagate the IllegalStateException.");
        assertEquals("second call failure", thrown.getMessage());
        verify(parentAppenderMock, times(2)).rawFileProperty();
    }
}
