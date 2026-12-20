package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_SBTest {

    @Test
    public void testAreOnSameFileStore() throws IOException, RolloverFailure {
        // ------------------------------------------------------------
        // 1) Positive case – two existing temporary files should be on the
        //    same file store and the method must return true.
        // ------------------------------------------------------------
        File fileA = Files.createTempFile("fstestA", ".tmp").toFile();
        File fileB = Files.createTempFile("fstestB", ".tmp").toFile();

        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(fileA, fileB);
            assertTrue("Two temporary files created in the same directory must be on the same file store", sameStore);
        } finally {
            // Clean up the temporary files – we keep fileA for the next step.
            fileB.delete();
        }

        // ------------------------------------------------------------
        // 2) Negative case – when one of the files does not exist the method
        //    must throw IllegalArgumentException (the first validation step).
        // ------------------------------------------------------------
        File nonExisting = new File("nonexistent_" + System.nanoTime());

        try {
            FileStoreUtil.areOnSameFileStore(fileA, nonExisting);
            fail("Expected IllegalArgumentException because the second file does not exist");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do.
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("does not exist"));
        } finally {
            // Clean up the remaining temporary file.
            fileA.delete();
        }
    }
}
