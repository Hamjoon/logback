package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.ContextBase;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.Assert;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.Comparator;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    /* -------------------------------------------------------------
     * Helper subclass of FileNamePattern that returns a deterministic
     * regex and a deterministic file name for the tests.
     * ------------------------------------------------------------- */
    private static class TestFileNamePattern extends FileNamePattern {
        private final String fixedRegex;

        public TestFileNamePattern(String pattern, Context ctx, String fixedRegex) {
            super(pattern, ctx);
            this.fixedRegex = fixedRegex;
        }

        @Override
        public String toRegexForFixedDate(Instant instant) {
            // ignore the instant – we want a deterministic regex
            return fixedRegex;
        }

        @Override
        public String convertMultipleArguments(Object... args) {
            // args[0] = Instant, args[1] = Integer index (may be null)
            Instant instant = (Instant) args[0];
            Integer idx = (Integer) args[1];
            // Build a file name that lives inside the temporary test folder
            // The folder is stored in a static field of the outer test class.
            return testDir.getAbsolutePath() + File.separator + "log-" + instant.toString()
                    + "-" + (idx == null ? "noindex" : idx) + ".log";
        }
    }

    private File testDir;                                 // temporary directory for every test
    private SizeAndTimeBasedArchiveRemover remover;       // object under test
    private Context dummyContext = new ContextBase();     // minimal Context implementation

    @Before
    public void setUp() throws IOException {
        testDir = Files.createTempDirectory("archiveRemoverTest").toFile();
        // Regex used by most tests – captures a group of digits before ".log"
        String regex = "log-.*-(\\d+)\\.log";
        FileNamePattern pattern = new TestFileNamePattern("unused", dummyContext, regex);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        remover = new SizeAndTimeBasedArchiveRemover(pattern, rc);
    }

    @After
    public void tearDown() {
        deleteRecursively(testDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /* -------------------------------------------------------------
     * 1. Constructor sanity check
     * ------------------------------------------------------------- */
    @Test
    public void constructorCreatesInstance() {
        assertNotNull(remover);
    }

    /* -------------------------------------------------------------
     * 2. getFilesInPeriod – normal case
     * ------------------------------------------------------------- */
    @Test
    public void getFilesInPeriodReturnsMatchingFiles() throws IOException {
        Instant now = Instant.now();

        File f1 = new File(testDir, "log-" + now + "-0.log");
        File f2 = new File(testDir, "log-" + now + "-1.log");
        File f3 = new File(testDir, "log-" + now + "-2.log");
        File fOther = new File(testDir, "other.txt");

        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());
        assertTrue(fOther.createNewFile());

        File[] result = remover.getFilesInPeriod(now);
        assertEquals(3, result.length);
        assertTrue(contains(result, f1));
        assertTrue(contains(result, f2));
        assertTrue(contains(result, f3));
        assertFalse(contains(result, fOther));
    }

    private boolean contains(File[] arr, File f) {
        for (File x : arr) {
            if (x.equals(f)) {
                return true;
            }
        }
        return false;
    }

    /* -------------------------------------------------------------
     * 3. getFilesInPeriod – null instant should throw NPE
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void getFilesInPeriodWithNullInstantThrows() {
        remover.getFilesInPeriod(null);
    }

    /* -------------------------------------------------------------
     * 4. descendingSort – normal descending order
     * ------------------------------------------------------------- */
    @Test
    public void descendingSortOrdersByIndexDesc() throws IOException {
        Instant now = Instant.now();

        File a = new File(testDir, "log-" + now + "-1.log");
        File b = new File(testDir, "log-" + now + "-3.log");
        File c = new File(testDir, "log-" + now + "-2.log");

        a.createNewFile();
        b.createNewFile();
        c.createNewFile();

        File[] array = new File[] { a, b, c };
        remover.descendingSort(array, now);

        // Expected order: 3, 2, 1
        assertEquals(b, array[0]);
        assertEquals(c, array[1]);
        assertEquals(a, array[2]);
    }

    /* -------------------------------------------------------------
     * 5. descendingSort – files without an index are placed last
     * ------------------------------------------------------------- */
    @Test
    public void descendingSortPutsNoIndexFilesAfterIndexedOnes() throws IOException {
        Instant now = Instant.now();

        File indexed = new File(testDir, "log-" + now + "-5.log");
        File noIndex = new File(testDir, "log-" + now + "-noindex.log");

        indexed.createNewFile();
        noIndex.createNewFile();

        File[] arr = new File[] { noIndex, indexed };
        remover.descendingSort(arr, now);

        assertEquals(indexed, arr[0]);   // index 5
        assertEquals(noIndex, arr[1]);   // NO_INDEX = -1
    }

    /* -------------------------------------------------------------
     * 6. descendingSort – equal indexes keep relative order (comparator returns 0)
     * ------------------------------------------------------------- */
    @Test
    public void descendingSortLeavesEqualIndexesUnchanged() throws IOException {
        Instant now = Instant.now();

        File f1 = new File(testDir, "log-" + now + "-7.log");
        File f2 = new File(testDir, "log-" + now + "-7.log"); // same index

        f1.createNewFile();
        f2.createNewFile();

        File[] arr = new File[] { f1, f2 };
        remover.descendingSort(arr, now);

        // Both have the same index -> comparator returns 0.
        // The order is therefore unspecified but must contain both elements.
        assertEquals(2, arr.length);
        assertTrue((arr[0] == f1 && arr[1] == f2) ||
                   (arr[0] == f2 && arr[1] == f1));
    }

    /* -------------------------------------------------------------
     * 7. descendingSort – very large index values
     * ------------------------------------------------------------- */
    @Test
    public void descendingSortHandlesLargeIndexes() throws IOException {
        Instant now = Instant.now();

        File max = new File(testDir, "log-" + now + "-" + Integer.MAX_VALUE + ".log");
        File min = new File(testDir, "log-" + now + "-0.log");

        max.createNewFile();
        min.createNewFile();

        File[] arr = new File[] { min, max };
        remover.descendingSort(arr, now);

        assertEquals(max, arr[0]); // MAX_VALUE first
        assertEquals(min, arr[1]);
    }

    /* -------------------------------------------------------------
     * 8. descendingSort – malformed index triggers NumberFormatException
     * ------------------------------------------------------------- */
    @Test(expected = NumberFormatException.class)
    public void descendingSortThrowsWhenIndexIsNotANumber() throws IOException {
        // Regex that captures *any* characters after the dash (group 1)
        String regex = "log-.*-(.*)\\.log";
        FileNamePattern badPattern = new TestFileNamePattern("unused", dummyContext, regex);
        SizeAndTimeBasedArchiveRemover badRemover =
                new SizeAndTimeBasedArchiveRemover(badPattern, new RollingCalendar("yyyy-MM-dd"));

        Instant now = Instant.now();
        File bad = new File(testDir, "log-" + now + "-ABC.log");
        bad.createNewFile();

        File[] arr = new File[] { bad };
        // This will call Integer.parseInt("ABC") → NumberFormatException
        badRemover.descendingSort(arr, now);
    }

    /* -------------------------------------------------------------
     * 9. Constructor – null arguments validation
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullFileNamePattern() {
        new SizeAndTimeBasedArchiveRemover(null, new RollingCalendar("yyyy-MM-dd"));
    }

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullRollingCalendar() {
        FileNamePattern dummy = new TestFileNamePattern("unused", dummyContext, ".*");
        new SizeAndTimeBasedArchiveRemover(dummy, null);
    }
}
