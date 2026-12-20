package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.StatusManager;


import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

import org.mockito.Mockito;
import ch.qos.logback.core.spi.Context;
import java.time.ZoneOffset;

/**
 * Unit tests for {@link SizeAndTimeBasedArchiveRemover}.
 *
 * The tests focus on the two overridden behaviours:
 * <ul>
 *   <li>{@code getFilesInPeriod(Instant)}</li>
 *   <li>{@code descendingSort(File[], Instant)}</li>
 * </ul>
 *
 * A small concrete subclass is used to expose the protected methods for direct testing.
 */
public class SizeAndTimeBasedArchiveRemoverTest {

    private File tempDir;
    private FileNamePattern fileNamePattern;
    private RollingCalendar rollingCalendar;
    private TestableSizeAndTimeBasedArchiveRemover remover;
    private Instant testInstant; // 2023‑03‑15T00:00:00Z

    /**
     * Helper subclass that makes the protected methods public.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover extends SizeAndTimeBasedArchiveRemover {
        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        File[] publicGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        void publicDescendingSort(File[] files, Instant instant) {
            super.descendingSort(files, instant);
        }
    }

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will act as the “log folder”
        tempDir = Files.createTempDirectory("logback-test-").toFile();
        tempDir.deleteOnExit();

        // mock a Context (required by FileNamePattern)
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(Mockito.mock(StatusManager.class));

        // pattern: <tempDir>/log-%d{yyyy-MM-dd}.%i.txt
        // %d → date, %i → integer index
        String pattern = tempDir.getAbsolutePath() + File.separator + "log-%d{yyyy-MM-dd}.%i.txt";
        fileNamePattern = new FileNamePattern(pattern, mockContext);

        // RollingCalendar that understands the same date pattern
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        remover = new TestableSizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // fixed instant used throughout the tests (2023‑03‑15)
        testInstant = Instant.parse("2023-03-15T00:00:00Z");
    }

    @After
    public void tearDown() {
        // clean up the temporary files
        for (File f : tempDir.listFiles()) {
            f.delete();
        }
        tempDir.delete();
    }

    /**
     * Utility to create a file that follows the pattern for a given instant and index.
     *
     * @param instant the instant that will be substituted for %d
     * @param index   the integer that will be substituted for %i
     * @return the created {@link File}
     */
    private File createFileFor(Instant instant, int index) {
        String filePath = fileNamePattern.convertMultipleArguments(instant, index);
        File f = new File(filePath);
        try {
            assertTrue("Failed to create test file " + f.getAbsolutePath(), f.createNewFile());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return f;
    }

    /**
     * Utility to create a file that follows the pattern for a given instant **without**
     * an integer index (i.e. the %i token is omitted). This allows us to test the
     * {@code NO_INDEX} handling path.
     */
    private File createFileWithoutIndex(Instant instant) {
        // Build the name manually: strip the ".%i" part from the pattern
        String base = fileNamePattern.convertMultipleArguments(instant, 0);
        // The generated name will contain ".0" where the index would be; replace it.
        String withoutIndex = base.replaceAll("\\.0(?=\\.txt$)", ".txt");
        File f = new File(withoutIndex);
        try {
            assertTrue("Failed to create test file without index " + f.getAbsolutePath(), f.createNewFile());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return f;
    }

    @Test
    public void testGetFilesInPeriodReturnsOnlyFilesFromRequestedDate() {
        // Files for the target date (2023‑03‑15)
        File f1 = createFileFor(testInstant, 1);
        File f2 = createFileFor(testInstant, 2);

        // Files for a different date (2023‑03‑16) – should be ignored
        Instant otherInstant = Instant.parse("2023-03-16T00:00:00Z");
        File fOther = createFileFor(otherInstant, 1);

        // Invoke the method under test
        File[] result = remover.publicGetFilesInPeriod(testInstant);

        // Verify that only the two files belonging to the target date are returned
        assertNotNull(result);
        assertEquals(2, result.length);
        assertThat(result, arrayContainingInAnyOrder(f1, f2));
        // Ensure the unrelated file is not present
        assertThat(result, not(arrayContaining(fOther)));
    }

    @Test
    public void testDescendingSortOrdersFilesByIndexDescending() {
        // Create three files with distinct indexes
        File fIdx5 = createFileFor(testInstant, 5);
        File fIdx2 = createFileFor(testInstant, 2);
        File fIdx9 = createFileFor(testInstant, 9);

        File[] array = new File[] { fIdx2, fIdx5, fIdx9 };
        remover.publicDescendingSort(array, testInstant);

        // Expected order: 9, 5, 2
        assertEquals(fIdx9, array[0]);
        assertEquals(fIdx5, array[1]);
        assertEquals(fIdx2, array[2]);
    }

    @Test
    public void testDescendingSortHandlesFilesWithoutIndex() {
        // Files with indexes
        File fIdx3 = createFileFor(testInstant, 3);
        File fIdx1 = createFileFor(testInstant, 1);

        // File that matches the date stem but lacks an integer index
        File fNoIdx = createFileWithoutIndex(testInstant);

        File[] array = new File[] { fNoIdx, fIdx1, fIdx3 };
        remover.publicDescendingSort(array, testInstant);

        // Indexed files should come first, ordered descending; the file without index last
        assertEquals(fIdx3, array[0]);
        assertEquals(fIdx1, array[1]);
        assertEquals(fNoIdx, array[2]);
    }

    @Test
    public void testDescendingSortStabilityWhenIndexesAreEqual() {
        // Two files with the same index value (2)
        File fA = createFileFor(testInstant, 2);
        File fB = createFileFor(testInstant, 2); // same index, different file name due to underlying OS ordering

        File[] array = new File[] { fB, fA };
        remover.publicDescendingSort(array, testInstant);

        // Since both indexes are equal, the comparator returns 0, meaning the relative order
        // should remain unchanged (stable sort). Arrays.sort is not guaranteed to be stable,
        // but the implementation returns 0 for equal indexes, which leaves the order as is.
        assertEquals(fB, array[0]);
        assertEquals(fA, array[1]);
    }

    @Test
    public void testCreateStemRegexProducesARegexContainingDatePart() throws Exception {
        // Use reflection to call the private method
        java.lang.reflect.Method method = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("createStemRegex", Instant.class);
        method.setAccessible(true);
        String regex = (String) method.invoke(remover, testInstant);

        // The regex should contain the formatted date part (2023-03-15) somewhere.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.of("UTC"));
        String expectedDate = formatter.format(testInstant);
        assertThat("Stem regex should contain the formatted date", regex, containsString(expectedDate));

        // The regex must be a valid pattern that can be compiled.
        Pattern compiled = Pattern.compile(regex);
        // Verify that a file name generated for the same instant matches the regex
        String sampleName = new File(fileNamePattern.convertMultipleArguments(testInstant, 0))
                .getName(); // name without path
        Matcher m = compiled.matcher(sampleName);
        assertTrue("Sample file name should match the stem regex", m.matches());
    }

    @Test
    public void testConstructorDoesNotThrow() {
        // The constructor is exercised in setUp(); this test simply ensures it can be called again.
        new SizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }
}
