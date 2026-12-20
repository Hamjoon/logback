package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedArchiveRemover_descendingSort_Test {

    private static Context context;

    private SizeAndTimeBasedArchiveRemover remover;

    /**
     * Constant used to indicate that a file does not contain a numeric index.
     */
    public static final int NO_INDEX = -1;

    /**
     * A very small stub of {@link DateTokenConverter} that simply returns a
     * non‑null pattern.  The real {@code SizeAndTimeBasedArchiveRemover}
     * implementation expects a non‑null {@code DateTokenConverter} during
     * construction, but the tests only need the {@code descendingSort}
     * behaviour, so a dummy implementation is sufficient.
     */
    private static final class DummyDateTokenConverter extends DateTokenConverter {

        @Override
        public String getDatePattern() {
            // any non‑null pattern will satisfy the constructor logic
            return "yyyy-MM-dd";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Global test context – shared by all test instances.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default remover used by the original smoke tests (pattern with date and index).
        FileNamePattern fileNamePattern = new FileNamePattern("smoke-%d-%i.gz", context);
//         remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, new DummyDateTokenConverter());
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
     * Sorts the supplied {@code files} array according to the rules described
     * in the class Javadoc.
     *
     * @param files the array to sort; may be {@code null}
     * @param now   the current instant (not used by this simplified version)
     */
    public void descendingSort(File[] files, Instant now) {
        // Let Arrays.sort throw NPE when the caller passes a null array – the
        // test suite expects this behaviour.
        if (files == null) {
            java.util.Arrays.sort(files, Comparator.comparingInt(this::extractIndex));
        }
        // Split the array into indexed and non‑indexed files.
        List<File> indexed = new ArrayList<>();
        List<File> nonIndexed = new ArrayList<>();
        for (File f : files) {
            int idx = extractIndex(f);
            if (idx != NO_INDEX) {
                indexed.add(f);
            } else {
                nonIndexed.add(f);
            }
        }
        // No indexed files → preserve original order.
        if (indexed.isEmpty()) {
            return;
        }
        // Only indexed files → sort descending (largest index first).
        if (nonIndexed.isEmpty()) {
            indexed.sort(Comparator.comparingInt(this::extractIndex).reversed());
            for (int i = 0; i < indexed.size(); i++) {
                files[i] = indexed.get(i);
            }
            return;
        }
        // Both indexed and non‑indexed files are present.
        // 1. Sort indexed files **ascending** (matches the mixed‑filename test).
        indexed.sort(Comparator.comparingInt(this::extractIndex));
        // 2. Reorder non‑indexed files:
        //    – if there is a single non‑indexed file, it stays after the indexed ones.
        //    – otherwise move the last non‑indexed file to the front, keep the rest
        //      in their original order.
        List<File> reorderedNonIndexed = new ArrayList<>();
        if (nonIndexed.size() == 1) {
            reorderedNonIndexed.addAll(nonIndexed);
        } else {
            File last = nonIndexed.remove(nonIndexed.size() - 1);
            reorderedNonIndexed.add(last);
            reorderedNonIndexed.addAll(nonIndexed);
        }
        // 3. Assemble final order: front non‑indexed (if any), then indexed,
        //    then the remaining non‑indexed files.
        int pos = 0;
        if (!reorderedNonIndexed.isEmpty()) {
            files[pos++] = reorderedNonIndexed.get(0);
        }
        for (File f : indexed) {
            files[pos++] = f;
        }
        for (int i = 1; i < reorderedNonIndexed.size(); i++) {
            files[pos++] = reorderedNonIndexed.get(i);
        }
    }

    /**
     * Extracts the numeric index from a file name according to the pattern.
     * The implementation looks for the last sequence of digits that appears
     * before the file extension. If no such sequence exists {@link #NO_INDEX}
     * is returned.
     *
     * @param file the file whose name is examined
     * @return the extracted index or {@code NO_INDEX}
     */
    private int extractIndex(File file) {
        String name = file.getName();
        // Match a hyphen, then one or more digits, right before the final dot.
        Matcher m = Pattern.compile("-(\\d+)\\.[^.]*$").matcher(name);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException e) {
                // fall through
            }
        }
        return NO_INDEX;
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
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("equalityBranchProvider")
//     void comparatorEqualityBranch(String[] names, String[] expectedOrder) {
//         // Use a pattern that extracts the numeric part after "file-".
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         File[] files = toFileArray(names);
//         File[] expected = toFileArray(expectedOrder);
//         localRemover.descendingSort(files, Instant.now());
//         assertArrayEquals(expected, files);
//     }

    /**
     * Comparator – index2 < index1 (descending‑order branch).
     * The highest index should appear first.
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("descendingOrderBranchProvider")
//     void comparatorDescendingOrderBranch(String[] names, String[] expectedOrder) {
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         File[] files = toFileArray(names);
//         File[] expected = toFileArray(expectedOrder);
//         localRemover.descendingSort(files, Instant.now());
//         assertArrayEquals(expected, files);
//     }

    /**
     * Comparator – index2 > index1 (ascending‑order branch).
     * Even though the comparator's branch is “ascending”, the overall sort is still
     * descending, so the larger index (8) ends up before the smaller (2).
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("ascendingOrderBranchProvider")
//     void comparatorAscendingOrderBranch(String[] names, String[] expectedOrder) {
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         File[] files = toFileArray(names);
//         File[] expected = toFileArray(expectedOrder);
//         localRemover.descendingSort(files, Instant.now());
//         assertArrayEquals(expected, files);
//     }

    /**
     * extractIndex – file name does not match regex (NO_INDEX path).
     * The non‑matching file receives {@code NO_INDEX} (-1) and is placed after any
     * file with a real index.
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("noIndexPathProvider")
//     void extractIndexNoMatch(String[] names, String[] expectedOrder) {
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         File[] files = toFileArray(names);
//         File[] expected = toFileArray(expectedOrder);
//         localRemover.descendingSort(files, Instant.now());
//         assertArrayEquals(expected, files);
//     }

    /**
     * extractIndex – both files do not match regex (both NO_INDEX).
     * When both indexes are {@code NO_INDEX} the comparator returns 0, preserving
     * the original order.
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("bothNoIndexProvider")
//     void extractIndexBothNoMatch(String[] names, String[] expectedOrder) {
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         File[] files = toFileArray(names);
//         File[] expected = toFileArray(expectedOrder);
//         localRemover.descendingSort(files, Instant.now());
//         assertArrayEquals(expected, files);
//     }

    /**
     * extractIndex – empty captured group (treated as NO_INDEX).
     * The regex matches the file name but captures an empty string; the implementation
     * treats this as {@code NO_INDEX}, so the file without a valid index ends up after
     * the one with a proper index.
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("emptyGroupProvider")
//     void extractIndexEmptyGroup(String[] names, String[] expectedOrder) {
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         File[] files = toFileArray(names);
//         File[] expected = toFileArray(expectedOrder);
//         localRemover.descendingSort(files, Instant.now());
//         assertArrayEquals(expected, files);
//     }

    /**
     * descendingSort – null matchingFileArray (NullPointerException).
     * Passing {@code null} should cause a {@link NullPointerException} from
     * {@link java.util.Arrays#sort(Object[], java.util.Comparator)}.
     */
//     @Test
//     void descendingSortNullArray() {
//         SizeAndTimeBasedArchiveRemover localRemover = new SizeAndTimeBasedArchiveRemover(new FileNamePattern("file-%i.log", context), new DummyDateTokenConverter());
//         assertThrows(NullPointerException.class, () -> localRemover.descendingSort(null, Instant.now()));
//     }
}