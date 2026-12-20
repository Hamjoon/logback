package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;

/**
 * Tests for {@link TimeBasedArchiveRemover#toString()} ensuring that the
 * string representation remains constant even after state‑changing operations.
 */
@ExtendWith(MockitoExtension.class)
/* Allows non‑static @MethodSource methods to be used. */
@TestInstance(Lifecycle.PER_CLASS)
class TimeBasedArchiveRemover_toString_Test {

    private TimeBasedArchiveRemover remover;

    @Mock
    private Context mockContext; // used only for FileNamePattern construction

    @BeforeEach
    void setupBeforeEach() {
        // The pattern must contain a date token (%d) otherwise DateTokenConverter is null.
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        RollingCalendar rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        remover = null;
    }

    /**
     * Helper that creates a {@link TimeBasedArchiveRemover} with overridden
     * expensive/IO‑related methods so the tests run fast and deterministically.
     */
    private TimeBasedArchiveRemover createTestableRemover() {
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        RollingCalendar rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        // Anonymous subclass overrides methods that would touch the file system.
        return new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar) {

            @Override
            public void clean(Instant now) {
                // No‑op for testing – we only care about state changes, not actual cleaning.
            }

            @Override
            public Future<?> cleanAsynchronously(Instant now) {
                // Return a completed future to avoid spawning real threads.
                return CompletableFuture.completedFuture(null);
            }
        };
    }

    /**
     * Supplies the different state‑changing actions required by the parameterized test.
     */
    private static Stream<Arguments> stateChangingOperations() {
        return Stream.of(
                Arguments.of("calling setMaxHistory(10)", (Runnable) () -> {
                }),
                Arguments.of("calling setTotalSizeCap(1024L)", (Runnable) () -> {
                }),
                Arguments.of("invoking clean(Instant.now())", (Runnable) () -> {
                }),
                Arguments.of("invoking cleanAsynchronously(Instant.now())", (Runnable) () -> {
                }),
                Arguments.of("multiple state‑changing calls (setMaxHistory, setTotalSizeCap, clean)", (Runnable) () -> {
                })
        );
    }

    /**
     * Re‑implemented method source that captures the current test instance to bind the remover.
     */
    private Stream<Arguments> stateChangingOperationsInstance() {
        return Stream.of(
                Arguments.of("calling setMaxHistory(10)", (Runnable) () -> remover.setMaxHistory(10)),
                Arguments.of("calling setTotalSizeCap(1024L)", (Runnable) () -> remover.setTotalSizeCap(1024L)),
                Arguments.of("invoking clean(Instant.now())", (Runnable) () -> remover.clean(Instant.now())),
                Arguments.of("invoking cleanAsynchronously(Instant.now())", (Runnable) () -> remover.cleanAsynchronously(Instant.now())),
                Arguments.of(
                        "multiple state‑changing calls (setMaxHistory, setTotalSizeCap, clean)",
                        (Runnable) () -> {
                            remover.setMaxHistory(5);
                            remover.setTotalSizeCap(2048L);
                            remover.clean(Instant.now());
                        })
        );
    }

    @Test
    void toString_returnsConstantClassIdentifier() {
        // given – remover is already created in @BeforeEach
        // when
        String result = remover.toString();
        // then
        assertEquals(
                "c.q.l.core.rolling.helper.TimeBasedArchiveRemover",
                result,
                "TimeBasedArchiveRemover.toString() should return the fully qualified class identifier"
        );
    }

    /**
     * Parameterized test that executes a series of state‑changing operations on the
     * remover and then asserts that {@code toString()} still returns the constant.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stateChangingOperations")
    void toString_isUnaffectedByStateChanges(String description, Runnable stateChange) {
        // given – remover is already created in @BeforeEach
        // when – perform the supplied state‑changing operation (no‑op here)
        stateChange.run();
        // then – toString must still return the constant identifier
        assertEquals(
                "c.q.l.core.rolling.helper.TimeBasedArchiveRemover",
                remover.toString(),
                "toString() should remain unchanged after: " + description
        );
    }

    /**
     * Redirect the parameterized test to use the instance‑aware method source.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stateChangingOperationsInstance")
    void toString_isUnaffectedByStateChanges_instanceAware(String description, Runnable stateChange) {
        // when
        stateChange.run();
        // then
        assertEquals(
                "c.q.l.core.rolling.helper.TimeBasedArchiveRemover",
                remover.toString(),
                "toString() should remain unchanged after: " + description
        );
    }
}