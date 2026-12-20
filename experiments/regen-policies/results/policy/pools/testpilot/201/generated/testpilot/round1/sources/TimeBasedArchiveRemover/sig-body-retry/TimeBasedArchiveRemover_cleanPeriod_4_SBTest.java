package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code cleanPeriod(Instant)} method of {@link TimeBasedArchiveRemover}.
 *
 * The test verifies that:
 * <ul>
 *   <li>All files returned by {@code getFilesInPeriod} are handed to {@code checkAndDeleteFile}
 *       (indirectly verified by checking that {@code File.delete()} is invoked).</li>
 *   <li>If {@code parentClean} is {@code true} and at least one file was found, the parent directory
 *       (as returned by {@code getParentDir}) is handed to {@code removeFolderIfEmpty}.</li>
 *   <li>No deletion or parent‑folder removal occurs when the period contains no files.</li>
 * </ul>
 */
public class TimeBasedArchiveRemover_cleanPeriod_4_SBTest {

    @Test
    public void testCleanPeriod() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a spy of the class under test and force parentClean = true
        // --------------------------------------------------------------------
        FileNamePattern fileNamePattern = mock(FileNamePattern.class);
        RollingCalendar rollingCalendar = mock(RollingCalendar.class);
        TimeBasedArchiveRemover remover = Mockito.spy(new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar));

        // make the private field 'parentClean' true
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.set(remover, true);

        // --------------------------------------------------------------------
        // 2. First scenario – period contains two files
        // --------------------------------------------------------------------
        Instant instant = Instant.now();

        File file1 = mock(File.class);
        File file2 = mock(File.class);
        File parentDir = mock(File.class);

        // Stub the protected helpers
        doReturn(new File[]{file1, file2}).when(remover).getFilesInPeriod(instant);
        doReturn(parentDir).when(remover).getParentDir(file1); // parent is derived from any file

        // Execute the method under test
        remover.cleanPeriod(instant);

        // Verify that each file was handed to checkAndDeleteFile (indirectly via delete())
        verify(file1).delete();
        verify(file2).delete();

        // Because parentClean == true and files were found, the parent directory must be cleaned
        verify(remover).removeFolderIfEmpty(parentDir);

        // --------------------------------------------------------------------
        // 3. Second scenario – period contains no files
        // --------------------------------------------------------------------
        // Reset interactions and stubs for a clean slate
        reset(remover, file1, file2, parentDir);
        // Keep parentClean true
        parentCleanField.set(remover, true);
        // Stub to return an empty array
        doReturn(new File[]{}).when(remover).getFilesInPeriod(instant);

        // Execute again
        remover.cleanPeriod(instant);

        // No file deletions should happen
        verify(file1, never()).delete();
        verify(file2, never()).delete();

        // No attempt to delete a parent folder should happen
        verify(remover, never()).removeFolderIfEmpty(any(File.class));
    }
}
