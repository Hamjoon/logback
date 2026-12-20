package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;

class FileFilterUtil_reverseSortFileArrayByName_Test {

    /**
     * Temporary directory that holds the test files.
     */
    private Path tempDir;

    /**
     * Array of files that will be passed to the method under test.
     */
    private File[] fileArray;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary directory for the test files.
        tempDir = Files.createTempDirectory("ffu-test-");
        // Create a few files with known names – these are used by the original tests.
        Files.createFile(tempDir.resolve("alpha.txt"));
        Files.createFile(tempDir.resolve("beta.txt"));
        Files.createFile(tempDir.resolve("gamma.txt"));
        Files.createFile(tempDir.resolve("delta.txt"));
        // Populate the array (order does not matter – we will verify sorting).
        fileArray = tempDir.toFile().listFiles(File::isFile);
        // Ensure we really got the files we expect.
        assertNotNull(fileArray);
        assertEquals(4, fileArray.length);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete all files created for the original tests.
        if (fileArray != null) {
            for (File f : fileArray) {
                try {
                    Files.deleteIfExists(f.toPath());
                } catch (IOException ignored) {
                }
            }
        }
        // Delete any stray files that might have been created by individual tests
        // (e.g., the duplicate‑name test or the identical‑names test).
        if (tempDir != null && Files.exists(tempDir)) {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(tempDir)) {
                for (Path p : ds) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }

    /**
     * Provides the exhaustive set of test cases described in the JSON document.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a human‑readable description (used as the test name)</li>
     *   <li>the input file‑name array (String[] – {@code null} entries represent a literal {@code null} element)</li>
     *   <li>the expected outcome – either a String[] with the expected order
     *       or the {@link NullPointerException} class when an exception is expected.</li>
     * </ul>
     */
    private static Stream<Arguments> provideReverseSortTestCases() {
        return Stream.of(// Typical case: unsorted array of three distinct file names
        Arguments.of("Typical case: unsorted array of three distinct file names", new String[] { "a.txt", "c.txt", "b.txt" }, new String[] { "c.txt", "b.txt", "a.txt" }), // Already sorted descending – should stay unchanged
        Arguments.of("Array already sorted in descending order must remain unchanged", new String[] { "z.log", "m.log", "a.log" }, new String[] { "z.log", "m.log", "a.log" }), // Empty array
        Arguments.of("Empty array should stay empty and not throw any exception", new String[] {}, new String[] {}), // Single element
        Arguments.of("Single‑element array should remain unchanged", new String[] { "only.txt" }, new String[] { "only.txt" }), // Duplicate names – order of equal elements is unspecified but they stay together
        Arguments.of("Array containing duplicate file names – duplicates compare equal", new String[] { "dup.txt", "dup.txt", "a.txt" }, new String[] { "dup.txt", "dup.txt", "a.txt" }), // Null array reference – expect NPE from Arrays.sort
        Arguments.of("Passing a null reference for the array should result in a NullPointerException", null, NullPointerException.class), // Null element inside array – expect NPE when comparator dereferences it
        Arguments.of("Array containing a null element causes NullPointerException", new String[] { "x.txt", null, "y.txt" }, NullPointerException.class), // Case‑sensitive ordering
        Arguments.of("Case‑sensitive lexical ordering (uppercase < lowercase)", new String[] { "Apple.txt", "banana.txt", "apple.txt" }, new String[] { "banana.txt", "apple.txt", "Apple.txt" }), // Unicode ordering
        Arguments.of("Unicode characters ordered by code points", new String[] { "é.txt", "e.txt", "è.txt" }, new String[] { "é.txt", "è.txt", "e.txt" }));
    }

    @Test
    void reverseSortFileArrayByName_sortsInDescendingLexicographicOrder() {
        // GIVEN – fileArray is populated in setupBeforeEach (unsorted order).
        // WHEN
        FileFilterUtil.reverseSortFileArrayByName(fileArray);
        // THEN – names should be in reverse alphabetical order.
        String[] expectedOrder = { "gamma.txt", "delta.txt", "beta.txt", "alpha.txt" };
        String[] actualOrder = Arrays.stream(fileArray).map(File::getName).toArray(String[]::new);
        assertArrayEquals(expectedOrder, actualOrder, "Files should be sorted in descending lexical order by name");
    }

    @Test
    void reverseSortFileArrayByName_handlesEmptyArrayGracefully() {
        // GIVEN
        File[] emptyArray = new File[0];
        // WHEN / THEN – should not throw any exception and remain empty.
        assertDoesNotThrow(() -> FileFilterUtil.reverseSortFileArrayByName(emptyArray));
        assertEquals(0, emptyArray.length);
    }

    @Test
    void reverseSortFileArrayByName_isStableForIdenticalNames() throws Exception {
        // GIVEN – create two files with the same name in different directories.
        Path otherDir = Files.createTempDirectory("ffu-test-other-");
        Files.createFile(otherDir.resolve("same.txt"));
        Files.createFile(tempDir.resolve("same.txt"));
        File[] mixedArray = new File[] { otherDir.resolve("same.txt").toFile(), tempDir.resolve("same.txt").toFile(), tempDir.resolve("alpha.txt").toFile() };
        // WHEN
        FileFilterUtil.reverseSortFileArrayByName(mixedArray);
        // THEN – the relative order of identical names is unspecified (Comparator only compares names),
        // but they should appear before "alpha.txt" because "same.txt" > "alpha.txt".
        assertTrue(mixedArray[0].getName().equals("same.txt"));
        assertTrue(mixedArray[1].getName().equals("same.txt"));
        assertEquals("alpha.txt", mixedArray[2].getName());
        // Cleanup the extra temporary directory and the extra file created in tempDir.
        Files.deleteIfExists(otherDir.resolve("same.txt"));
        Files.deleteIfExists(otherDir);
        Files.deleteIfExists(tempDir.resolve("same.txt"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideReverseSortTestCases")
    void reverseSortFileArrayByName_parameterised(String description, String[] inputNames, Object expectedOutcome) throws IOException {
        // -----------------------------------------------------------------
        // GIVEN – build the File[] according to the supplied inputNames.
        // -----------------------------------------------------------------
        File[] underTestArray;
        if (inputNames == null) {
            // The test case explicitly wants a null reference.
            underTestArray = null;
        } else {
            // Create files for every non‑null name inside the temporary directory.
            List<File> files = new ArrayList<>();
            int dupCounter = 0;
            for (String name : inputNames) {
                if (name == null) {
                    // preserve the null element in the array
                    files.add(null);
                } else {
                    Path filePath = tempDir.resolve(name);
                    if (Files.exists(filePath)) {
                        // Duplicate name – place the file in a sub‑directory so the name stays the same.
                        Path subDir = tempDir.resolve("dupSub" + dupCounter++);
                        Files.createDirectory(subDir);
                        filePath = subDir.resolve(name);
                    }
                    Files.createFile(filePath);
                    files.add(filePath.toFile());
                }
            }
            underTestArray = files.toArray(new File[0]);
        }
        // -----------------------------------------------------------------
        // WHEN / THEN – invoke the method and verify the expected result.
        // -----------------------------------------------------------------
        if (expectedOutcome instanceof Class && ((Class<?>) expectedOutcome).isAssignableFrom(NullPointerException.class)) {
            // Expect a NullPointerException (either because the array itself is null
            // or because it contains a null element that the comparator will dereference).
            assertThrows(NullPointerException.class, () -> FileFilterUtil.reverseSortFileArrayByName(underTestArray), description);
        } else {
            // Normal successful sorting case.
            assertDoesNotThrow(() -> FileFilterUtil.reverseSortFileArrayByName(underTestArray), description);
            // Extract the file names after sorting (skip any possible nulls – they would have
            // caused an exception already, so at this point the array should contain only non‑nulls).
            String[] actualNames = Arrays.stream(underTestArray).map(File::getName).toArray(String[]::new);
            String[] expectedNames = (String[]) expectedOutcome;
            assertArrayEquals(expectedNames, actualNames, () -> description + " – sorted order does not match expectation");
        }
        // -----------------------------------------------------------------
        // CLEAN‑UP – delete any files we created for this parameterised test.
        // -----------------------------------------------------------------
        if (underTestArray != null) {
            for (File f : underTestArray) {
                if (f != null) {
                    try {
                        Files.deleteIfExists(f.toPath());
                    } catch (IOException ignored) {
                    }
                }
            }
        }
    }
}
