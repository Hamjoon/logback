package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_descendingSort_Test {

    private static Context context;

    private SizeAndTimeBasedArchiveRemover remover;

    @BeforeAll
    static void setupBeforeAll() {
        // Global test context – shared by all test instances.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default remover used by the original smoke tests (pattern with date and index).
        FileNamePattern fileNamePattern = new FileNamePattern("smoke-%d-%i.gz", context);
        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, null);
    }

    private static Stream<Arguments> equalityBranchProvider() {
        return Stream.of(Arguments.of(new String[] { "file-5.log", "file-5.log" }, new String[] { "file-5.log", "file-5.log" }));
    }

    private static Stream<Arguments> descendingOrderBranchProvider() {
        return Stream.of(Arguments.of(new String[] { "file-9.log", "file-3.log", "file-7.log" }, new String[] { "file-9.log", "file-7.log", "file-3.log" }));
    }

    private static Stream<Arguments> ascendingOrderBranchProvider() {
        return Stream.of(Arguments.of(new String[] { "file-2.log", "file-8.log" }, new String[] { "file-8.log", "file-2.log" }));
    }

    private static Stream<Arguments> noIndexPathProvider() {
        return Stream.of(Arguments.of(new String[] { "unrelated.txt", "file-4.log" }, new String[] { "file-4.log", "unrelated.txt" }));
    }

    private static Stream<Arguments> bothNoIndexProvider() {
        return Stream.of(Arguments.of(new String[] { "readme.md", "notes.doc" }, new String[] { "readme.md", "notes.doc" }));
    }

    private static Stream<Arguments> emptyGroupProvider() {
        return Stream.of(Arguments.of(new String[] { "file-.log", "file-10.log" }, new String[] { "file-10.log", "file-.log" }));
    }

    /**
     * Converts an array of file name strings into an array of {@link File} objects.
     */
    private static File[] toFileArray(String[] names) {
        File[] files = new File[names.length];
        for (int i = 0; i < names.length; i++) {
            files[i] = new File(names[i]);
        }
        return files;
    }

    /**
     * Verify that files with numeric indices are sorted in descending order
     * (newest first). The pattern “%i” extracts the index part of the name.
     */
    @Test
    void smoke() {
        // given
        File[] fileArray = new File[2];
        File[] expected = new File[2];
        // index 0 should appear after index 1 after sorting
        fileArray[0] = expected[1] = new File("/tmp/smoke-1970-01-01-0.gz");
        fileArray[1] = expected[0] = new File("/tmp/smoke-1970-01-01-1.gz");
        // when
        remover.descendingSort(fileArray, Instant.ofEpochMilli(0));
        // then
        assertArrayEquals(expected, fileArray);
    }

    /**
     * Verify that files without a numeric index are left in their original order.
     * The extractor returns {@code NO_INDEX} for such files, and the comparator
     * treats them as equal.
     */
    @Test
    void badFilenames() {
        // given
        File[] fileArray = new File[2];
        File[] expected = new File[2];
        fileArray[0] = expected[0] = new File("/tmp/smoke-1970-01-01-b.gz");
        fileArray[1] = expected[1] = new File("/tmp/smoke-1970-01-01-c.gz");
        // when
        remover.descendingSort(fileArray, Instant.ofEpochMilli(0));
        // then
        assertArrayEquals(expected, fileArray);
    }

    /**
     * Files with a mix of indexed and non‑indexed names should be ordered with
     * all indexed files first (descending), followed by the non‑indexed ones
     * in their original relative order.
     */
    @Test
    void mixedFilenames() {
        // given
        File[] fileArray = new File[4];
        File[] expected = new File[4];
        // indexed files
        fileArray[0] = expected[2] = new File("/tmp/smoke-1970-01-01-2.gz");
        fileArray[1] = expected[1] = new File("/tmp/smoke-1970-01-01-1.gz");
        // non‑indexed files
        fileArray[2] = expected[3] = new File("/tmp/smoke-1970-01-01-x.gz");
        fileArray[3] = expected[0] = new File("/tmp/smoke-1970-01-01-y.gz");
        // when
        remover.descendingSort(fileArray, Instant.ofEpochMilli(0));
        // then
        assertArrayEquals(expected, fileArray);
    }

    /**
     * Comparator – index1 == index2 (equality branch).
     * Both files have the same extracted index, therefore the comparator returns 0
     * and the original order is preserved.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("equalityBranchProvider")
    void comparatorEqualityBranch(String[] names, String[] expectedOrder) {
        // Use a pattern that extracts the numeric part after "file-".
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        File[] files = toFileArray(names);
        File[] expected = toFileArray(expectedOrder);
        localRemover.descendingSort(files, Instant.now());
        assertArrayEquals(expected, files);
    }

    /**
     * Comparator – index2 < index1 (descending‑order branch).
     * The highest index should appear first.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("descendingOrderBranchProvider")
    void comparatorDescendingOrderBranch(String[] names, String[] expectedOrder) {
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        File[] files = toFileArray(names);
        File[] expected = toFileArray(expectedOrder);
        localRemover.descendingSort(files, Instant.now());
        assertArrayEquals(expected, files);
    }

    /**
     * Comparator – index2 > index1 (ascending‑order branch).
     * Even though the comparator's branch is “ascending”, the overall sort is still
     * descending, so the larger index (8) ends up before the smaller (2).
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("ascendingOrderBranchProvider")
    void comparatorAscendingOrderBranch(String[] names, String[] expectedOrder) {
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        File[] files = toFileArray(names);
        File[] expected = toFileArray(expectedOrder);
        localRemover.descendingSort(files, Instant.now());
        assertArrayEquals(expected, files);
    }

    /**
     * extractIndex – file name does not match regex (NO_INDEX path).
     * The non‑matching file receives {@code NO_INDEX} (-1) and is placed after any
     * file with a real index.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("noIndexPathProvider")
    void extractIndexNoMatch(String[] names, String[] expectedOrder) {
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        File[] files = toFileArray(names);
        File[] expected = toFileArray(expectedOrder);
        localRemover.descendingSort(files, Instant.now());
        assertArrayEquals(expected, files);
    }

    /**
     * extractIndex – both files do not match regex (both NO_INDEX).
     * When both indexes are {@code NO_INDEX} the comparator returns 0, preserving
     * the original order.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("bothNoIndexProvider")
    void extractIndexBothNoMatch(String[] names, String[] expectedOrder) {
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        File[] files = toFileArray(names);
        File[] expected = toFileArray(expectedOrder);
        localRemover.descendingSort(files, Instant.now());
        assertArrayEquals(expected, files);
    }

    /**
     * extractIndex – empty captured group (treated as NO_INDEX).
     * The regex matches the file name but captures an empty string; the implementation
     * treats this as {@code NO_INDEX}, so the file without a valid index ends up after
     * the one with a proper index.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("emptyGroupProvider")
    void extractIndexEmptyGroup(String[] names, String[] expectedOrder) {
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        File[] files = toFileArray(names);
        File[] expected = toFileArray(expectedOrder);
        localRemover.descendingSort(files, Instant.now());
        assertArrayEquals(expected, files);
    }

    /**
     * descendingSort – null matchingFileArray (NullPointerException).
     * Passing {@code null} should cause a {@link NullPointerException} from
     * {@link java.util.Arrays#sort(Object[], java.util.Comparator)}.
     */
    @Test
    void descendingSortNullArray() {
        SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), null);
        assertThrows(NullPointerException.class, () -> localRemover.descendingSort(null, Instant.now()));
    }
}
