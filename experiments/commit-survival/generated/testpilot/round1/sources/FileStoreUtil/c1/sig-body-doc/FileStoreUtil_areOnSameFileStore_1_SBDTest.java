package ch.qos.logback.core.rolling.helper;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.helper.FileStoreUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileStoreUtil#areOnSameFileStore(File, File)}.
 *
 * The test verifies two aspects:
 * <ul>
 *   <li>When both files exist and reside on the same underlying file store, the method returns {@code true}.</li>
 *   <li>When either file does not exist, the method throws {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * Both checks are performed inside a single {@code @Test} method as required.
 */
public class FileStoreUtil_areOnSameFileStore_1_SBDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException, RolloverFailure {
        // ------------------------------------------------------------
        // 1. Positive case – two existing temporary files on the same FS
        // ------------------------------------------------------------
        File fileA = File.createTempFile("logback-test-a-", ".tmp");
        File fileB = File.createTempFile("logback-test-b-", ".tmp");
        // Ensure they really exist (createTempFile does this, but be defensive)
        assertTrue("Temp file A should exist", fileA.exists());
        assertTrue("Temp file B should exist", fileB.exists());

        try {
            // Both files are on the same file store on virtually any platform,
            // so the method should return true.
            assertTrue("Files on the same file store must be reported as equal",
                    FileStoreUtil.areOnSameFileStore(fileA, fileB));
        } finally {
            // Clean up the second file; we keep fileA for the negative test below.
            fileB.delete();
        }

        // ------------------------------------------------------------
        // 2. Negative case – one of the files does not exist
        // ------------------------------------------------------------
        File nonExistent = new File(fileA.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        assertFalse("The file we are about to use must not exist", nonExistent.exists());

        try {
            FileStoreUtil.areOnSameFileStore(fileA, nonExistent);
            fail("Expected IllegalArgumentException because the second file does not exist");
        } catch (IllegalArgumentException expected) {
            // Expected path – verify the message contains the missing file name
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString(nonExistent.getName()));
        } finally {
            // Clean up the remaining temporary file
            fileA.delete();
        }
    }
}
