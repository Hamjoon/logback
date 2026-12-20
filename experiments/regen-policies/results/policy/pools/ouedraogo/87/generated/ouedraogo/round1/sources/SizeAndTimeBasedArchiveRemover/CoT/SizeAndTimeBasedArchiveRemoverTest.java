package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /**
     * Helper subclass that makes the protected methods of {@link SizeAndTimeBasedArchiveRemover}
     * visible for the test suite.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover extends SizeAndTimeBasedArchiveRemover {

        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        File[] invokeGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        void invokeDescendingSort(File[] files, Instant instant) {
            super.descendingSort(files, instant);
        }
    }

    /**
     * 1. PUBLIC API – constructor
     */
    @Test
    public void testConstructorCreatesInstance() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover(fnp, rc);
        assertNotNull(remover);
    }

    /**
     * 2. PROTECTED METHOD – getFilesInPeriod
     *
     * Verify that only files that match the generated stem‑regex are returned.
     */
    @Test
    public void testGetFilesInPeriodReturnsOnlyMatchingFiles() throws IOException {
        // pattern: log-<date>.<index>.log  (index is optional)
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        // create a temporary directory that will act as the parent folder
        File parent = tmpFolder.newFolder("logs");

        // instant for 2023‑01‑01
        Instant instant = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // matching files
        File f1 = new File(parent, "log-2023-01-01.0.log");
        File f2 = new File(parent, "log-2023-01-01.1.log");
        File f3 = new File(parent, "log-2023-01-01.log"); // index omitted – still matches because %i may be empty
        f1.createNewFile();
        f2.createNewFile();
        f3.createNewFile();

        // non‑matching files
        new File(parent, "log-2023-01-02.0.log").createNewFile(); // different date
        new File(parent, "other-2023-01-01.0.log").createNewFile(); // different stem
        new File(parent, "log-2023-01-01.txt").createNewFile(); // wrong extension

        // invoke the method
        File[] result = remover.invokeGetFilesInPeriod(instant);

        // we expect exactly the three matching files, order is not defined
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList(f1, f2, f3)));
    }

    /**
     * 3. PROTECTED METHOD – descendingSort (normal case with indexes)
     *
     * Files should be sorted **descending** by the numeric index captured by the pattern.
     */
    @Test
    public void testDescendingSortOrdersByIndexDescending() throws IOException {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        // create dummy File objects (they do not need to exist on disk for sorting)
        File fLow  = new File("log-2023-01-01.1.log");  // index 1
        File fMid  = new File("log-2023-01-01.5.log");  // index 5
        File fHigh = new File("log-2023-01-01.10.log"); // index 10

        File[] files = new File[]{fLow, fMid, fHigh};

        // instant that matches the date part of the filenames
        Instant instant = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // perform the descending sort
        remover.invokeDescendingSort(files, instant);

        // expected order: high, mid, low
        assertArrayEquals(new File[]{fHigh, fMid, fLow}, files);
    }

    /**
     * 4. PROTECTED METHOD – descendingSort (files without an index)
     *
     * When the pattern does not contain an integer token, every file receives NO_INDEX
     * and the comparator should consider them equal – the original order must be preserved.
     */
    @Test
    public void testDescendingSortKeepsOriginalOrderWhenNoIndex() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.log", null); // no %i token
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        File f1 = new File("log-2023-01-01.log");
        File f2 = new File("log-2023-01-01.log"); // same name, different object
        File f3 = new File("log-2023-01-01.log");

        File[] files = new File[]{f1, f2, f3};

        Instant instant = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        remover.invokeDescendingSort(files, instant);

        // order must stay exactly as it was before sorting
        assertArrayEquals(new File[]{f1, f2, f3}, files);
    }

    /**
     * 5. Edge case – duplicate indexes
     *
     * When two files have the same extracted index the comparator returns 0.
     * The sort must be stable – the relative order of equal‑index files should not change.
     */
    @Test
    public void testDescendingSortStabilityWithDuplicateIndexes() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        File fA = new File("log-2023-01-01.3.log"); // index 3
        File fB = new File("log-2023-01-01.3.log"); // same index, different object
        File fC = new File("log-2023-01-01.7.log"); // higher index

        File[] files = new File[]{fA, fB, fC};

        Instant instant = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        remover.invokeDescendingSort(files, instant);

        // Expected order: fC (index 7) first, then fA and fB keep their original relative order
        assertArrayEquals(new File[]{fC, fA, fB}, files);
    }

    /**
     * 6. Edge case – null instant passed to protected methods.
     *
     * The implementation should throw a NullPointerException when a null Instant is supplied,
     * because the regex generation relies on a non‑null Instant.
     */
    @Test(expected = NullPointerException.class)
    public void testGetFilesInPeriodWithNullInstantThrowsNPE() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        remover.invokeGetFilesInPeriod(null);
    }

    /**
     * 7. Edge case – null instant passed to descendingSort throws NPE.
     */
    @Test(expected = NullPointerException.class)
    public void testDescendingSortWithNullInstantThrowsNPE() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        File[] dummy = new File[]{new File("log-2023-01-01.0.log")};
        remover.invokeDescendingSort(dummy, null);
    }

    /**
     * 8. Edge case – empty array passed to descendingSort should be handled gracefully.
     */
    @Test
    public void testDescendingSortWithEmptyArrayDoesNotFail() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover(fnp, rc);

        File[] empty = new File[0];
        Instant instant = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

        // should simply return without exception
        remover.invokeDescendingSort(empty, instant);
        assertEquals(0, empty.length);
    }
}
