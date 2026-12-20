package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileStoreUtil#areOnSameFileStore(File, File)}.
 */
public class FileStoreUtil_areOnSameFileStore_1_SDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // ------------------------------------------------------------
        // 1) Two existing temporary files – they must reside on the same
        //    file store, therefore the method should return {@code true}.
        // ------------------------------------------------------------
        File file1 = File.createTempFile("fstest1", ".log");
        File file2 = File.createTempFile("fstest2", ".log");
        // Ensure they are removed after the JVM exits.
        file1.deleteOnExit();
        file2.deleteOnExit();

        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(file1, file2);
            assertTrue("Two existing files in the same directory should be on the same file store", sameStore);
        } catch (RolloverFailure e) {
            fail("Unexpected RolloverFailure for existing files: " + e.getMessage());
        }

        // ------------------------------------------------------------
        // 2) One existing file and one non‑existent file – the method is
        //    documented to assume both files exist, so it should throw an
        //    {@link IllegalArgumentException} (the current implementation does
        //    this). The test now verifies that behaviour.
        // ------------------------------------------------------------
        File nonExistent = new File(file1.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".log");
        assertFalse("The file must not exist for this part of the test", nonExistent.exists());

        try {
            FileStoreUtil.areOnSameFileStore(file1, nonExistent);
            fail("Expected IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException e) {
            // The exact message is implementation‑dependent; we only verify that
            // an exception of the correct type is thrown and that it mentions the
            // missing file.
            assertThat(e.getMessage(), Matchers.containsString("does not exist"));
        } catch (RolloverFailure e) {
            // In case the implementation changes to throw RolloverFailure, keep
            // the test robust by also accepting it.
            assertThat(e.getMessage(), Matchers.containsString("does not exist"));
        }
    }
}
