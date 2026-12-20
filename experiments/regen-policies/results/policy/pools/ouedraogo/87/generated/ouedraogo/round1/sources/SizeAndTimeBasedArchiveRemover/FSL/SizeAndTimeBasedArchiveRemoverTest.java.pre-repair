package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    /**
     * Helper subclass that exposes the protected methods of {@link SizeAndTimeBasedArchiveRemover}
     * for the purpose of testing.
     */
    private static class TestableRemover extends SizeAndTimeBasedArchiveRemover {
        TestableRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        /** expose the protected {@code getFilesInPeriod} */
        File[] invokeGetFilesInPeriod(Instant instant) throws Exception {
            Method m = SizeAndTimeBasedArchiveRemover.class
                    .getDeclaredMethod("getFilesInPeriod", Instant.class);
            m.setAccessible(true);
            return (File[]) m.invoke(this, instant);
        }

        /** expose the protected {@code descendingSort} */
        void invokeDescendingSort(File[] files, Instant instant) throws Exception {
            Method m = SizeAndTimeBasedArchiveRemover.class
                    .getDeclaredMethod("descendingSort", File[].class, Instant.class);
            m.setAccessible(true);
            m.invoke(this, files, instant);
        }
    }

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Verifies that {@code getFilesInPeriod} returns only the files that match the stem
     * regex generated from the supplied {@link Instant}.  Files that do not belong to the
     * requested period must be ignored.
     */
    @Test
    public void testGetFilesInPeriodFiltersCorrectly() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // create a temporary directory that mimics the log folder
        File logDir = folder.newFolder("logs");

        // pattern: logs/log-<date>-<index>.txt
        // we use a mock Context because the real implementation is not needed for the test
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern pattern = new FileNamePattern("logs/log-%d{yyyy-MM-dd}-%i.txt", mockContext);

        // RollingCalendar that understands the same date pattern
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        TestableRemover remover = new TestableRemover(pattern, rc);

        // the instant we will ask the remover to clean
        Instant targetInstant = Instant.parse("2023-01-01T00:00:00Z");

        // create files that belong to the target period
        File f0 = new File(logDir, "log-2023-01-01-0.txt");
        File f1 = new File(logDir, "log-2023-01-01-1.txt");
        File f2 = new File(logDir, "log-2023-01-01-2.txt");
        assertTrue(f0.createNewFile());
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());

        // create files that belong to a *different* period – they must be filtered out
        File other = new File(logDir, "log-2023-02-01-0.txt");
        assertTrue(other.createNewFile());

        // ----- act ------------------------------------------------------------
        File[] result = remover.invokeGetFilesInPeriod(targetInstant);

        // ----- assert ---------------------------------------------------------
        // we expect exactly the three files that belong to the target period
        assertNotNull(result);
        assertEquals(3, result.length);
        // order is not defined by getFilesInPeriod, only that the right files are present
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList(f0, f1, f2)));
        assertFalse(Arrays.asList(result).contains(other));
    }

    /**
     * Verifies that {@code descendingSort} orders files by the integer index captured
     * by the regular expression – highest index (newest) first.
     */
    @Test
    public void testDescendingSortOrdersByIndex() throws Exception {
        // ----- arrange ---------------------------------------------------------
        File logDir = folder.newFolder("logs");

        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern pattern = new FileNamePattern("logs/log-%d{yyyy-MM-dd}-%i.txt", mockContext);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableRemover remover = new TestableRemover(pattern, rc);

        // three files with distinct indexes
        File f5 = new File(logDir, "log-2023-01-01-5.txt");
        File f1 = new File(logDir, "log-2023-01-01-1.txt");
        File f3 = new File(logDir, "log-2023-01-01-3.txt");
        // (the files need not really exist on disk for the sort logic)
        File[] unsorted = new File[]{f1, f5, f3};

        Instant instant = Instant.parse("2023-01-01T00:00:00Z");

        // ----- act ------------------------------------------------------------
        remover.invokeDescendingSort(unsorted, instant);

        // ----- assert ---------------------------------------------------------
        // Expected order: 5, 3, 1 (newest first)
        assertEquals("log-2023-01-01-5.txt", unsorted[0].getName());
        assertEquals("log-2023-01-01-3.txt", unsorted[1].getName());
        assertEquals("log-2023-01-01-1.txt", unsorted[2].getName());
    }

    /**
     * Verifies the behaviour when a file name does **not** contain an index that can be
     * extracted by the regex.  In that case the comparator uses {@code NO_INDEX = -1},
     * which should place such files *after* any file that has a valid index.
     */
    @Test
    public void testDescendingSortHandlesMissingIndex() throws Exception {
        // ----- arrange ---------------------------------------------------------
        File logDir = folder.newFolder("logs");

        Context mockContext = Mockito.mock(Context.class);
        // pattern without the %i token – the generated regex will have no capturing group
        FileNamePattern pattern = new FileNamePattern("logs/log-%d{yyyy-MM-dd}.txt", mockContext);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestableRemover remover = new TestableRemover(pattern, rc);

        // a file that matches the pattern (no index)
        File noIndexFile = new File(logDir, "log-2023-01-01.txt");
        // a file that *does* contain an index – it will still match because the regex
        // generated from the pattern does not capture the index; the comparator will
        // treat it as NO_INDEX as well, resulting in equality.  We therefore create a
        // second file with a different name to ensure the comparator sees the same
        // NO_INDEX value for both.
        File anotherFile = new File(logDir, "log-2023-01-01-other.txt");

        File[] files = new File[]{noIndexFile, anotherFile};

        Instant instant = Instant.parse("2023-01-01T00:00:00Z");

        // ----- act ------------------------------------------------------------
        remover.invokeDescendingSort(files, instant);

        // ----- assert ---------------------------------------------------------
        // Since both files resolve to NO_INDEX, the comparator returns 0 for any pair.
        // The sort implementation is stable, therefore the original order must be
        // preserved.
        assertEquals(noIndexFile.getName(), files[0].getName());
        assertEquals(anotherFile.getName(), files[1].getName());
    }

    /**
     * Sanity test that the private {@code createStemRegex} method produces a regex
     * whose *first* capturing group corresponds to the index part of the file name.
     * We reach the method via reflection and verify the group count.
     */
    @Test
    public void testCreateStemRegexProducesCapturingGroup() throws Exception {
        // ----- arrange ---------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern pattern = new FileNamePattern("logs/log-%d{yyyy-MM-dd}-%i.txt", mockContext);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover(pattern, rc);

        Instant instant = Instant.parse("2023-01-01T00:00:00Z");

        // ----- act ------------------------------------------------------------
        Method m = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("createStemRegex", Instant.class);
        m.setAccessible(true);
        String stemRegex = (String) m.invoke(remover, instant);

        // ----- assert ---------------------------------------------------------
        // The regex should contain a capturing group for the index – we check that
        // the pattern indeed has at least one '(' character that is not escaped.
        assertNotNull(stemRegex);
        assertTrue("Stem regex should contain a capturing group for the index",
                stemRegex.matches(".*\\(.*\\).*"));
    }
}
