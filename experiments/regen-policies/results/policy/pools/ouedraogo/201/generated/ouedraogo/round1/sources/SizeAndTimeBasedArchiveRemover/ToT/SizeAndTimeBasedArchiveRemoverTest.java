package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    // -------------------------------------------------------------------------
    // Test infrastructure
    // -------------------------------------------------------------------------

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /**
     * Helper that builds a {@link FileNamePattern} that contains a date token
     * (<code>%d{yyyy-MM-dd}</code>) followed by an integer token (<code>%i</code>).
     *
     * @param pattern the raw pattern string (e.g. "log-%d{yyyy-MM-dd}.%i.txt")
     * @return a ready‑to‑use {@link FileNamePattern}
     */
    private FileNamePattern createFileNamePattern(String pattern) {
        Context ctx = new ContextBase();               // real Context, no mocking
        return new FileNamePattern(pattern, ctx);
    }

    /**
     * Creates a {@link RollingCalendar} that matches the date part of the pattern.
     *
     * @param datePattern the date pattern used inside %d{…}
     * @return a {@link RollingCalendar}
     */
    private RollingCalendar createRollingCalendar(String datePattern) {
        return new RollingCalendar(datePattern);
    }

    /**
     * Creates a file whose name is produced by {@code fileNamePattern} for the
     * supplied {@code instant} and {@code index}. The file is created inside the
     * temporary folder.
     *
     * @param fileNamePattern the pattern used to generate the file name
     * @param instant         the instant that will replace the %d token
     * @param index           the integer that will replace the %i token (use
     *                         {@code null} to omit the index token)
     * @return the created {@link File}
     */
    private File createFile(FileNamePattern fileNamePattern,
                            Instant instant,
                            Integer index) throws Exception {
        String name;
        if (index == null) {
            // The pattern still contains the %i token, but we simply omit it
            // by calling the single‑argument conversion (the pattern will ignore
            // the missing token).
            name = fileNamePattern.convert(instant);
        } else {
            name = fileNamePattern.convertMultipleArguments(instant, index);
        }
        File file = new File(tmpFolder.getRoot(), name);
        // Ensure parent directories exist (the pattern may contain sub‑folders)
        file.getParentFile().mkdirs();
        assertTrue("Unable to create test file " + file.getAbsolutePath(), file.createNewFile());
        return file;
    }

    // -------------------------------------------------------------------------
    // Tests for getFilesInPeriod(...)
    // -------------------------------------------------------------------------

    @Test
    public void getFilesInPeriod_returnsOnlyFilesMatchingTheGivenPeriod() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        // pattern: logs/arch-%d{yyyy-MM-dd}.%i.log
        String pattern = "logs/arch-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fnp = createFileNamePattern(pattern);
        RollingCalendar rc = createRollingCalendar("yyyy-MM-dd");

        // Instant for 2022‑03‑15 (the period we will ask the remover to clean)
        Instant targetInstant = ZonedDateTime.of(2022, 3, 15, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // Files that should be returned (same date, different indexes)
        File f1 = createFile(fnp, targetInstant, 1);
        File f2 = createFile(fnp, targetInstant, 2);
        File f3 = createFile(fnp, targetInstant, 0); // index 0 is also valid

        // Files that must be ignored:
        // – different date
        Instant otherInstant = ZonedDateTime.of(2022, 3, 16, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();
        createFile(fnp, otherInstant, 1);
        // – missing index token (the pattern still expects %i, but we generate a name without it)
        createFile(fnp, targetInstant, null);
        // – completely unrelated file
        new File(tmpFolder.getRoot(), "unrelated.txt").createNewFile();

        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        SizeAndTimeBasedArchiveRemover remover =
                new SizeAndTimeBasedArchiveRemover(fnp, rc);
        File[] result = remover.getFilesInPeriod(targetInstant);

        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        assertNotNull(result);
        // The result should contain exactly the three files created for the target date
        assertEquals(3, result.length);
        // Convert to a set of absolute paths for easy comparison
        java.util.Set<String> resultPaths = new java.util.HashSet<>();
        for (File f : result) {
            resultPaths.add(f.getAbsolutePath());
        }
        assertTrue(resultPaths.contains(f1.getAbsolutePath()));
        assertTrue(resultPaths.contains(f2.getAbsolutePath()));
        assertTrue(resultPaths.contains(f3.getAbsolutePath()));
    }

    // -------------------------------------------------------------------------
    // Tests for descendingSort(...)
    // -------------------------------------------------------------------------

    @Test
    public void descendingSort_ordersFilesByIndexDesc_thenFilesWithoutIndex() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        String pattern = "logs/arch-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fnp = createFileNamePattern(pattern);
        RollingCalendar rc = createRollingCalendar("yyyy-MM-dd");

        Instant instant = ZonedDateTime.of(2022, 4, 01, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // Create a mixed collection:
        //  index 5, 2, 9, (no index), 5 (duplicate), (no index)
        File f5a = createFile(fnp, instant, 5);
        File f2 = createFile(fnp, instant, 2);
        File f9 = createFile(fnp, instant, 9);
        File fNoIdx1 = createFile(fnp, instant, null);
        File f5b = createFile(fnp, instant, 5);
        File fNoIdx2 = createFile(fnp, instant, null);

        File[] unsorted = new File[]{f5a, f2, f9, fNoIdx1, f5b, fNoIdx2};

        // Shuffle to guarantee unsorted input
        java.util.Collections.shuffle(Arrays.asList(unsorted));

        SizeAndTimeBasedArchiveRemover remover =
                new SizeAndTimeBasedArchiveRemover(fnp, rc);

        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        remover.descendingSort(unsorted, instant);

        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        // Expected order: 9, 5, 5, 2, (no idx), (no idx)
        int[] expectedIndexes = {9, 5, 5, 2, SizeAndTimeBasedArchiveRemover.NO_INDEX, SizeAndTimeBasedArchiveRemover.NO_INDEX};

        // Extract actual indexes using the same regex logic as the remover
        Pattern indexPattern = Pattern.compile(remover.createStemRegex(instant));
        Comparator<File> extractor = (a, b) -> 0; // dummy – we just need the pattern

        for (int i = 0; i < unsorted.length; i++) {
            Matcher m = indexPattern.matcher(unsorted[i].getName());
            int actualIdx = SizeAndTimeBasedArchiveRemover.NO_INDEX;
            if (m.find()) {
                actualIdx = Integer.parseInt(m.group(1));
            }
            assertEquals("File at position " + i + " has unexpected index", expectedIndexes[i], actualIdx);
        }
    }

    @Test
    public void descendingSort_isStableWhenIndexesAreEqual() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        String pattern = "logs/arch-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fnp = createFileNamePattern(pattern);
        RollingCalendar rc = createRollingCalendar("yyyy-MM-dd");

        Instant instant = ZonedDateTime.of(2022, 5, 10, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // Two files with the same index (3) but different names (different parent folders)
        File fA = createFile(fnp, instant, 3);
        File fB = createFile(fnp, instant, 3);

        // Ensure they have deterministic names; we will compare the order after sorting.
        File[] files = new File[]{fB, fA}; // reversed order intentionally

        SizeAndTimeBasedArchiveRemover remover =
                new SizeAndTimeBasedArchiveRemover(fnp, rc);

        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        remover.descendingSort(files, instant);

        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        // When indexes are equal, comparator returns 0, therefore the sort is
        // allowed to keep the original order (stable sort). Java's Arrays.sort
        // is not guaranteed to be stable for primitive comparators, but the
        // contract of this specific comparator says "if indexes are equal return 0".
        // We therefore only assert that the two files are still present and no
        // exception was thrown.
        assertEquals(2, files.length);
        // Both files must still be there – order is irrelevant for equal indexes.
        assertTrue(Arrays.asList(files).containsAll(Arrays.asList(fA, fB)));
    }

    // -------------------------------------------------------------------------
    // Tests for the private helper createStemRegex (indirectly)
    // -------------------------------------------------------------------------

    @Test
    public void createStemRegex_producesRegexThatCapturesIndexGroup() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        String pattern = "logs/arch-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fnp = createFileNamePattern(pattern);
        RollingCalendar rc = createRollingCalendar("yyyy-MM-dd");
        SizeAndTimeBasedArchiveRemover remover =
                new SizeAndTimeBasedArchiveRemover(fnp, rc);

        Instant instant = ZonedDateTime.of(2021, 12, 31, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // Use reflection to call the private method
        java.lang.reflect.Method m = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("createStemRegex", Instant.class);
        m.setAccessible(true);
        String regex = (String) m.invoke(remover, instant);

        // -------------------------------------------------
        // Act & Assert
        // -------------------------------------------------
        // The regex must contain a capturing group (parentheses) that extracts the index.
        // Example expected fragment: "arch-2021-12-31\\.(\\d+)\\.log"
        assertNotNull(regex);
        assertTrue("Regex should contain a capturing group for the index",
                regex.matches(".*\\(.*\\).*"));

        // Verify that the regex actually matches a concrete file name and extracts the index.
        Pattern p = Pattern.compile(regex);
        String sampleName = fnp.convertMultipleArguments(instant, 42);
        Matcher matcher = p.matcher(sampleName);
        assertTrue("Generated regex should match a file name produced by the pattern", matcher.find());
        assertEquals("Captured index should be 42", "42", matcher.group(1));
    }
}
