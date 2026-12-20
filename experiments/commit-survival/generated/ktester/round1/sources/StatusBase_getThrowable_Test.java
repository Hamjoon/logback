package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusBase_getThrowable_Test {

    private InfoStatus statusWithThrowable;

    private InfoStatus statusWithoutThrowable;

    private RuntimeException expectedThrowable;

    @BeforeEach
    void setupBeforeEach() {
        // a concrete StatusBase implementation that can carry a Throwable
        expectedThrowable = new RuntimeException("expected");
        statusWithThrowable = new InfoStatus("message with throwable", this, expectedThrowable);
        statusWithoutThrowable = new InfoStatus("message without throwable", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        statusWithThrowable = null;
        statusWithoutThrowable = null;
        expectedThrowable = null;
    }

    /**
     * Provides arguments for {@link #getThrowable_parameterisedTests}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the initial {@link Throwable} to be passed to the constructor (or {@code null})</li>
     *   <li>a flag indicating whether a child {@link Status} should be added after construction</li>
     *   <li>a description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> getThrowableProvider() {
        return Stream.of(// 1. No throwable supplied → expect null
        Arguments.of(null, false, "null throwable, no child"), // 2. Regular Exception instance
        Arguments.of(new Exception("test exception"), false, "Exception instance, no child"), // 3. Error instance
        Arguments.of(new Error("serious error"), false, "Error instance, no child"), // 4. RuntimeException that will be mutated after retrieval
        Arguments.of(new RuntimeException("mutable"), false, "Mutable RuntimeException, no child"), // 5. Exception with a child added afterwards – throwable must stay unchanged
        Arguments.of(new Exception("unchanged"), true, "Exception with child added"));
    }

    @Test
    void getThrowable_returnsProvidedThrowable() {
        // given – set up in @BeforeEach
        // when
        Throwable actual = statusWithThrowable.getThrowable();
        // then
        assertNotNull(actual, "Throwable should not be null when supplied via constructor");
        assertSame(expectedThrowable, actual, "Returned Throwable should be the same instance that was passed to the constructor");
    }

    @Test
    void getThrowable_returnsNullWhenNoThrowableProvided() {
        // given – statusWithoutThrowable created without a Throwable
        // when
        Throwable actual = statusWithoutThrowable.getThrowable();
        // then
        assertNull(actual, "Throwable should be null when none was supplied to the constructor");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("getThrowableProvider")
    void getThrowable_parameterisedTests(Throwable initialThrowable, boolean addChild, String description) {
        // -------------------------------------------------------------
        // Arrange – create a concrete StatusBase (InfoStatus) instance
        // -------------------------------------------------------------
        InfoStatus status = (initialThrowable == null) ? new InfoStatus("msg", this) : new InfoStatus("msg", this, initialThrowable);
        // If the test case requires a child, add one now
        if (addChild) {
            status.add(new InfoStatus("child", this));
        }
        // -------------------------------------------------------------
        // Act – retrieve the throwable via the method under test
        // -------------------------------------------------------------
        Throwable retrieved = status.getThrowable();
        // -------------------------------------------------------------
        // Assert – behaviour depends on the input scenario
        // -------------------------------------------------------------
        if (initialThrowable == null) {
            // Case 1: no throwable supplied
            assertNull(retrieved, "When no throwable is supplied to the constructor, getThrowable() must return null.");
        } else {
            // For all non‑null cases we expect the exact same instance back
            assertNotNull(retrieved, "Retrieved throwable should not be null when one was supplied.");
            assertSame(initialThrowable, retrieved, "getThrowable() must return the exact instance that was passed to the constructor.");
            // Additional checks for the mutable RuntimeException case
            if (initialThrowable instanceof RuntimeException && !addChild) {
                // Mutate the retrieved throwable by adding a suppressed exception
                RuntimeException mutable = (RuntimeException) retrieved;
                Exception suppressed = new Exception("suppressed");
                mutable.addSuppressed(suppressed);
                // Retrieve again and verify the mutation is reflected internally
                Throwable afterMutation = status.getThrowable();
                assertSame(mutable, afterMutation, "The stored throwable reference should remain the same after external mutation.");
                assertArrayEquals(new Throwable[] { suppressed }, afterMutation.getSuppressed(), "Suppressed exception should be present in the internal throwable.");
            }
            // Additional check for the "add child" scenario – ensure throwable unchanged
            if (addChild) {
                assertSame(initialThrowable, retrieved, "Adding child statuses must not alter the stored throwable.");
            }
        }
    }
}