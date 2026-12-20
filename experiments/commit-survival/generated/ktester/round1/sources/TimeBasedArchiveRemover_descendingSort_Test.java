package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_descendingSort_Test {

    // -------------------------------------------------------------------------
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    @Mock
    Context mockContext;

    // -------------------------------------------------------------------------
    TestableTimeBasedArchiveRemover remover;

    /**
     * A thin concrete subclass that:
     * <ul>
     *   <li>exposes {@code descendingSort} via a public wrapper</li>
     *   <li>overrides {@code computeParentCleaningFlag} to avoid any logic that
     *   depends on the real {@link FileNamePattern} implementation.</li>
     * </ul>
     */
    static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        // expose the protected method for testing
        void callDescendingSort(File[] matchingFileArray, Instant instant) {
            super.descendingSort(matchingFileArray, instant);
        }

        // make the constructor safe for mocks – the real implementation inspects the pattern
        @Override
        boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
            // For the purpose of these unit tests the exact value is irrelevant.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of TimeBasedArchiveRemover calls computeParentCleaningFlag.
        // Our Testable subclass overrides that method, so we can safely pass mocks.
        remover = new TestableTimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    /**
     * Supplies the exhaustive set of inputs described in the JSON test cases.
     *
     * @return a stream of arguments: the {@code File[]} array, the {@code Instant},
     *         and a human‑readable description used as the test name.
     */
    static Stream<Arguments> descendingSortProvider() {
        // 1. Empty array + concrete instant
        Arguments case1 = Arguments.of(new File[0], Instant.parse("2023-01-01T00:00:00Z"), "empty array with a valid instant");
        // 2. Non‑empty array with real files, valid instant
        Arguments case2 = Arguments.of(new File[] { new File("/tmp/log1.txt"), new File("/tmp/log2.txt") }, Instant.now(), "non‑empty array of existing files with current instant");
        // 3. Null array + valid instant
        Arguments case3 = Arguments.of(null, Instant.now(), "null array with a valid instant");
        // 4. Non‑null array + null instant
        Arguments case4 = Arguments.of(new File[] { new File("/tmp/log.txt") }, null, "single file array with null instant");
        // 5. Both parameters null
        Arguments case5 = Arguments.of(null, null, "both array and instant are null");
        // 6. Array containing a null element
        Arguments case6 = Arguments.of(new File[] { new File("/tmp/logA.txt"), null, new File("/tmp/logB.txt") }, Instant.parse("2025-12-31T23:59:59Z"), "array with a null entry among valid files");
        // 7. Duplicate File references
        File duplicate = new File("/tmp/log.txt");
        Arguments case7 = Arguments.of(new File[] { duplicate, duplicate }, Instant.now(), "array with duplicate File references");
        // 8. Non‑existent files
        Arguments case8 = Arguments.of(new File[] { new File("/nonexistent/path1.log"), new File("/nonexistent/path2.log") }, Instant.parse("1970-01-01T00:00:00Z"), "non‑existent file paths with epoch instant");
        // 9. Directory File objects
        Arguments case9 = Arguments.of(new File[] { new File("/tmp"), new File("/var") }, Instant.now(), "array containing directory File objects");
        // 10. Large array (50 elements) to test handling of bigger inputs
        File[] largeArray = new File[50];
        for (int i = 0; i < largeArray.length; i++) {
            largeArray[i] = new File("/tmp/file" + i + ".log");
        }
        Arguments case10 = Arguments.of(largeArray, Instant.now(), "large array of 50 File objects");
        // 11. Empty array with null instant
        Arguments case11 = Arguments.of(new File[0], null, "empty array combined with null instant");
        return Stream.of(case1, case2, case3, case4, case5, case6, case7, case8, case9, case10, case11);
    }

    @Test
    void descendingSort_withNullArray_doesNotThrow() {
        // given
        File[] files = null;
        Instant now = Instant.now();
        // when / then
        assertDoesNotThrow(() -> remover.callDescendingSort(files, now));
    }

    @Test
    void descendingSort_withEmptyArray_doesNotThrow() {
        // given
        File[] files = new File[0];
        Instant now = Instant.now();
        // when / then
        assertDoesNotThrow(() -> remover.callDescendingSort(files, now));
    }

    @Test
    void descendingSort_doesNotInteractWithFileElements() {
        // given
        File file1 = mock(File.class);
        File file2 = mock(File.class);
        File[] files = new File[] { file1, file2 };
        Instant now = Instant.now();
        // when
        remover.callDescendingSort(files, now);
        // then – the protected implementation is a no‑op, therefore no interaction
        verifyNoInteractions(file1, file2);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("descendingSortProvider")
    void descendingSort_variousScenarios(File[] matchingFileArray, Instant instant, String description) {
        // Preserve a copy of the original array (or null) for later comparison
        File[] before = matchingFileArray == null ? null : matchingFileArray.clone();
        // The method must never throw, regardless of the inputs
        assertDoesNotThrow(() -> remover.callDescendingSort(matchingFileArray, instant), "descendingSort should not throw for: " + description);
        // Verify that the array (if any) is unchanged – same length and same element references
        if (before != null) {
            assertArrayEquals(before, matchingFileArray, "Array must remain unchanged for: " + description);
        } else {
            assertNull(matchingFileArray, "Array should stay null for: " + description);
        }
    }
}
