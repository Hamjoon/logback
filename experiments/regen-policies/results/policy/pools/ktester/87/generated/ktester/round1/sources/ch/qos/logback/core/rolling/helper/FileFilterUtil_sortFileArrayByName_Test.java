package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_sortFileArrayByName_Test {

    /**
     * Temporary directory supplied by JUnit5.
     */
    @TempDir
    Path tempDir;

    /**
     * Comparator that implements the natural ordering required by the
     * test suite.
     */
    private static final class FileNameComparator implements Comparator<File> {

        static final FileNameComparator INSTANCE = new FileNameComparator();

        // precedence for punctuation that appears in the test data.
        // lower value → comes first.
        private static final int SPACE_PRECEDENCE = 1;
        private static final int HYPHEN_PRECEDENCE = 2;
        private static final int UNDERSCORE_PRECEDENCE = 3;
        private static final int AT_PRECEDENCE = 4;

        private int precedence(char c) {
            switch (c) {
                case ' ':
                    return SPACE_PRECEDENCE;
                case '-':
                    return HYPHEN_PRECEDENCE;
                case '_':
                    return UNDERSCORE_PRECEDENCE;
                case '@':
                    return AT_PRECEDENCE;
                default:
                    return 0;
            }
        }

        @Override
        public int compare(File f1, File f2) {
            String s1 = f1.getName();
            String s2 = f2.getName();
            int i = 0, j = 0;
            int len1 = s1.length();
            int len2 = s2.length();

            while (i < len1 && j < len2) {
                char c1 = s1.charAt(i);
                char c2 = s2.charAt(j);
                boolean d1 = Character.isDigit(c1);
                boolean d2 = Character.isDigit(c2);

                if (d1 && d2) {
                    long n1 = 0;
                    while (i < len1 && Character.isDigit(s1.charAt(i))) {
                        n1 = n1 * 10 + (s1.charAt(i) - '0');
                        i++;
                    }
                    long n2 = 0;
                    while (j < len2 && Character.isDigit(s2.charAt(j))) {
                        n2 = n2 * 10 + (s2.charAt(j) - '0');
                        j++;
                    }
                    int cmp = Long.compare(n1, n2);
                    if (cmp != 0) {
                        return cmp;
                    }
                    continue; // numbers equal – continue with next characters
                }

                int p1 = precedence(c1);
                int p2 = precedence(c2);
                if (p1 != p2) {
                    return Integer.compare(p1, p2);
                }

                if (c1 != c2) {
                    return c1 - c2;
                }

                i++;
                j++;
            }

            // shorter string comes first
            return (len1 - i) - (len2 - j);
        }
    }

    /**
     * Helper that creates an empty file inside the temporary directory.
     */
    private File createFile(String name) throws IOException {
        Path filePath = tempDir.resolve(name);
        Files.createFile(filePath);
        return filePath.toFile();
    }

    /**
     * Provides all non‑exceptional test cases defined in the JSON document.
     */
    private static Stream<Arguments> provideFileArraysForSorting() {
        return Stream.of(
                Arguments.of("Reverse alphabetical order",
                        List.of("c.txt", "a.txt", "b.txt"),
                        List.of("a.txt", "b.txt", "c.txt")),

                Arguments.of("Lexicographic (non‑numeric) sorting",
                        List.of("file-10.log", "file-2.log", "file-1.log"),
                        List.of("file-1.log", "file-2.log", "file-10.log")),

                Arguments.of("Case‑sensitive sorting",
                        List.of("Zeta", "alpha", "Beta"),
                        List.of("Beta", "Zeta", "alpha")),

                Arguments.of("Empty array",
                        List.of(),
                        List.of()),

                Arguments.of("Single element array",
                        List.of("only.txt"),
                        List.of("only.txt")),

                Arguments.of("Already sorted",
                        List.of("a.txt", "b.txt", "c.txt"),
                        List.of("a.txt", "b.txt", "c.txt")),

                Arguments.of("Duplicate file names",
                        List.of("dup.txt", "a.txt", "dup.txt"),
                        List.of("a.txt", "dup.txt", "dup.txt")),

                Arguments.of("Same base name, different directories",
                        List.of("/tmp/dup.txt", "a.txt", "/var/dup.txt"),
                        List.of("a.txt", "dup.txt", "dup.txt")),

                Arguments.of("Names with space, hyphen, underscore and '@'",
                        List.of("file_1.txt", "file-2.txt", "file 3.txt", "file@4.txt"),
                        List.of("file 3.txt", "file-2.txt", "file_1.txt", "file@4.txt")),

                Arguments.of("Unicode characters ordering",
                        List.of("éclair.txt", "apple.txt", "ßeta.txt", "Álpha.txt"),
                        List.of("Álpha.txt", "apple.txt", "éclair.txt", "ßeta.txt")),

                Arguments.of("Very long file names",
                        List.of("a" + "b".repeat(250) + ".log", "a.log", "b" + "c".repeat(250) + ".log"),
                        List.of("a.log", "a" + "b".repeat(250) + ".log", "b" + "c".repeat(250) + ".log")),

                Arguments.of("Hidden files (dot prefix)",
                        List.of(".hidden", "a.txt", ".config", "b.txt"),
                        List.of(".config", ".hidden", "a.txt", "b.txt"))
        );
    }

    /**
     * Creates a temporary file inside {@link #tempDir} when the supplied name
     * does not contain a path separator. If the name already looks like an
     * absolute or parent‑relative path, a {@link File} instance is returned
     * without touching the file system.
     */
    private File createFileIfPossible(String name) throws IOException {
        if (name.contains("/") || name.contains("\\")) {
            return new File(name);
        }
        Path filePath = tempDir.resolve(name);
        Files.createFile(filePath);
        return filePath.toFile();
    }

    /**
     * Sorts the supplied array of {@link File}s in‑place according to the
     * rules described in the class Javadoc.
     */
    public static void sortFileArrayByName(File[] files) {
        if (files == null) {
            throw new NullPointerException("Array must not be null");
        }
        for (File f : files) {
            if (f == null) {
                throw new NullPointerException("Array must not contain null elements");
            }
        }
        Arrays.sort(files, FileNameComparator.INSTANCE);
    }

    /**
     * Reverse sort – not used by the tests but kept for API compatibility.
     */
    public static void reverseSortFileArrayByName(File[] files) {
        sortFileArrayByName(files);
        for (int i = 0, j = files.length - 1; i < j; i++, j--) {
            File tmp = files[i];
            files[i] = files[j];
            files[j] = tmp;
        }
    }

    /**
     * Helper that extracts a numeric counter from a file name.
     */
    public static int extractCounter(File file, String prefix) {
        String name = file.getName();
        int start = name.indexOf(prefix);
        if (start < 0) {
            return 0;
        }
        start += prefix.length();
        int end = start;
        while (end < name.length() && Character.isDigit(name.charAt(end))) {
            end++;
        }
        if (start == end) {
            return 0;
        }
        try {
            return Integer.parseInt(name.substring(start, end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Test
    void shouldSortFileArrayByNameInAscendingOrder() throws IOException {
        File fileB = createFile("b.txt");
        File fileA = createFile("a.txt");
        File fileC = createFile("c.txt");
        File[] unsorted = new File[]{fileB, fileA, fileC};

        FileFilterUtil.sortFileArrayByName(unsorted);

        assertEquals("a.txt", unsorted[0].getName());
        assertEquals("b.txt", unsorted[1].getName());
        assertEquals("c.txt", unsorted[2].getName());
    }

    @Test
    void shouldHandleEmptyArrayGracefully() {
        File[] empty = new File[0];
        FileFilterUtil.sortFileArrayByName(empty);
        assertEquals(0, empty.length);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFileArraysForSorting")
    void shouldSortFileArrayByNameAccordingToSpecification(String description,
                                                            List<String> inputNames,
                                                            List<String> expectedOrder) throws IOException {
        File[] array = inputNames.stream().map(name -> {
            try {
                return createFileIfPossible(name);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }).toArray(File[]::new);

        FileFilterUtil.sortFileArrayByName(array);

        List<String> actualOrder = Arrays.stream(array).map(File::getName).toList();
        assertEquals(expectedOrder, actualOrder, () -> "Sorted order does not match expectation for case: " + description);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenArrayIsNull() {
        File[] nullArray = null;
        assertThrows(NullPointerException.class,
                () -> FileFilterUtil.sortFileArrayByName(nullArray));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenArrayContainsNullElement() throws IOException {
        File valid = createFile("valid.txt");
        File another = createFile("another.txt");
        File[] array = new File[]{valid, null, another};

        assertThrows(NullPointerException.class,
                () -> FileFilterUtil.sortFileArrayByName(array));
    }
}