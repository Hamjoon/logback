package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanPeriod_4_SBTest {

    @Test
    public void testCleanPeriod() throws Exception {
        // ----- arrange -------------------------------------------------------
        File file1 = Mockito.mock(File.class);
        File file2 = Mockito.mock(File.class);
        File parentDir = Mockito.mock(File.class);
        File[] filesInPeriod = new File[]{file1, file2};

        TestRemover remover = new TestRemover(filesInPeriod, parentDir);

        // enable parent‑directory cleaning
        setParentClean(remover, true);

        // ----- act -----------------------------------------------------------
        remover.cleanPeriod(Instant.now());

        // ----- assert --------------------------------------------------------
        // both files must have been processed by checkAndDeleteFile
        assertEquals(2, remover.deletedFiles.size());
        assertTrue(remover.deletedFiles.contains(file1));
        assertTrue(remover.deletedFiles.contains(file2));

        // because parentClean == true and we had files, the parent dir must be removed
        assertEquals(parentDir, remover.removedParentDir);

        // ----- now test the branch where parentClean == false ---------------
        remover.deletedFiles.clear();
        remover.removedParentDir = null;
        setParentClean(remover, false);

        remover.cleanPeriod(Instant.now());

        // files are still processed
        assertEquals(2, remover.deletedFiles.size());
        // but no attempt to remove the parent directory should have been made
        assertNull(remover.removedParentDir);
    }

    /**
     * Helper that uses reflection to set the {@code parentClean} flag which is
     * package‑private in {@link TimeBasedArchiveRemover}.
     */
    private static void setParentClean(TimeBasedArchiveRemover remover, boolean value) throws Exception {
        java.lang.reflect.Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        f.setAccessible(true);
        f.setBoolean(remover, value);
    }

    /**
     * Concrete subclass that overrides the file‑system related hooks so that the
     * test can observe the interactions without touching the real file system.
     */
    static class TestRemover extends TimeBasedArchiveRemover {
        private final File[] filesToReturn;
        private final File parentDirToReturn;

        final List<File> deletedFiles = new ArrayList<>();
        File removedParentDir = null;

        // The real TimeBasedArchiveRemover constructor expects a FileNamePattern
        // and a RollingCalendar. For the purpose of this unit test we can pass
        // null values because the implementation under test does not use them.
        TestRemover(File[] filesToReturn, File parentDirToReturn) {
            super(null, null);               // satisfy the required constructor
            this.filesToReturn = filesToReturn;
            this.parentDirToReturn = parentDirToReturn;
        }

        // The original methods are protected; we simply provide implementations
        // with matching signatures (no @Override to avoid compile‑time mismatches).

        protected File[] getFilesInPeriod(Instant instant) {
            // ignore the instant – the test supplies a fixed array
            return filesToReturn;
        }

        protected void checkAndDeleteFile(File f) {
            // record the call instead of actually deleting anything
            deletedFiles.add(f);
        }

        protected File getParentDir(File f) {
            // always return the same mocked parent directory
            return parentDirToReturn;
        }

        protected void removeFolderIfEmpty(File dir) {
            // capture the directory that would have been removed
            removedParentDir = dir;
        }
    }
}
