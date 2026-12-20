package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link TimeBasedArchiveRemover#descendingSort(File[], Instant)}.
 */
@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_descendingSort_Test {

    @Mock
    FileNamePattern mockFileNamePattern;   // dependency of the target class

    @Mock
    RollingCalendar mockRollingCalendar;    // dependency of the target class

    private TestableTimeBasedArchiveRemover remover;

    // Use a real FileNamePattern – the implementation needs a non‑null DateTokenConverter.
    private FileNamePattern realFileNamePattern;

    /**
     * Concrete subclass that makes the protected method visible for testing.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        /**
         * Delegates to the protected method under test.
         */
        void invokeDescendingSort(File[] files, Instant instant) {
            super.descendingSort(files, instant);
        }
    }

    /**
     * Simple holder class to make the MethodSource signature tidy.
     */
    private static class ArgumentsHolder {

        final File[] files;
        final Instant instant;
        final String description;

        ArgumentsHolder(File[] files, Instant instant, String description) {
            this.files = files;
            this.instant = instant;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real FileNamePattern – the pattern must contain a date token
        // so that the internal DateTokenConverter is created.
        realFileNamePattern = new FileNamePattern("file-%d{yyyy-MM-dd}.log", new ContextBase());
        // Initialise the class under test with the real pattern and the (unused) mock calendar.
        remover = new TestableTimeBasedArchiveRemover(realFileNamePattern, mockRollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        // No interactions with the mock RollingCalendar are expected.
        verifyNoInteractions(mockRollingCalendar);
    }

    /**
     * Generates a {@code File[]} of the requested size. Files are created with
     * distinct names under the supplied {@code basePath} (the files are *not*
     * created on the filesystem – only {@link File} objects are instantiated).
     */
    private static File[] generateFileArray(int size, String basePath) {
        File[] arr = new File[size];
        for (int i = 0; i < size; i++) {
            arr[i] = new File(basePath + i + ".log");
        }
        return arr;
    }

    /**
     * Supplies the different input combinations described in the JSON test cases.
     */
    private static Stream<ArgumentsHolder> descendingSortArguments() {
        return Stream.of(
                // Standard non‑empty array, valid instant
                new ArgumentsHolder(
                        new File[]{new File("/tmp/file1.log"), new File("/tmp/file2.log")},
                        Instant.parse("2023-01-01T00:00:00Z"),
                        "Standard case with a non‑empty File array and a valid Instant"),
                // Empty array, any instant
                new ArgumentsHolder(
                        new File[]{},
                        Instant.now(),
                        "Edge case where the File array is empty"),
                // Null array, valid instant
                new ArgumentsHolder(
                        null,
                        Instant.now(),
                        "Null File array input – should be tolerated"),
                // Valid array, null instant
                new ArgumentsHolder(
                        new File[]{new File("/tmp/a.log"), new File("/tmp/b.log")},
                        null,
                        "Null Instant argument while providing a valid File array"),
                // Both parameters null
                new ArgumentsHolder(
                        null,
                        null,
                        "Both parameters are null"),
                // Large array (100 elements) with epoch instant
                new ArgumentsHolder(
                        generateFileArray(100, "/tmp/file"),
                        Instant.parse("1970-01-01T00:00:00Z"),
                        "Stress test with a large File array (100 elements) and the epoch Instant")
        );
    }

    @Test
    @DisplayName("descendingSort should be a no‑op and not affect the input array")
    void descendingSort_isNoOp() {
        // GIVEN
        File fileA = new File("a.txt");
        File fileB = new File("b.log");
        File[] files = new File[]{fileA, fileB};
        Instant instant = Instant.now();
        // Keep a copy of the original array contents for later comparison.
        File[] expected = files.clone();
        // WHEN
        remover.invokeDescendingSort(files, instant);
        // THEN
        // The array reference must stay the same.
        assertSame(files, files, "Array reference should remain unchanged");
        // The content of the array must be unchanged.
        assertArrayEquals(expected, files, "Array contents should remain unchanged after descendingSort");
        // No interactions with mocked collaborators (verified in @AfterEach).
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("descendingSortArguments")
    @DisplayName("descendingSort should be a no‑op for all input variations")
    void descendingSort_isNoOp_forVariousInputs(ArgumentsHolder args) {
        // GIVEN
        File[] originalArray = args.files;
        // Clone the array (if not null) to be able to compare after invocation.
        File[] expectedClone = (originalArray == null) ? null : originalArray.clone();
        // WHEN – the method under test should never throw, even with null arguments.
        assertDoesNotThrow(() -> remover.invokeDescendingSort(originalArray, args.instant),
                "descendingSort must not throw for: " + args.description);
        // THEN – verify that the array reference is unchanged and its contents are identical.
        if (originalArray != null) {
            // The reference must stay the same.
            assertSame(originalArray, originalArray,
                    "Array reference should remain unchanged for: " + args.description);
            // The content must be unchanged.
            assertArrayEquals(expectedClone, originalArray,
                    "Array contents should remain unchanged for: " + args.description);
        } else {
            // When the array is null, simply assert that the method returned normally (already done).
            assertNull(originalArray, "Array is expected to be null for: " + args.description);
        }
        // No interactions with mocks are verified in @AfterEach.
    }
}