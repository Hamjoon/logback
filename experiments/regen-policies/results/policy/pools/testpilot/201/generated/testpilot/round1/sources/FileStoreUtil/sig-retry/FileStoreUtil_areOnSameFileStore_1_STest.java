package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_STest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // ----- positive case: two existing files on the same file store -----
        Path path1 = Files.createTempFile("fstest1", ".tmp");
        Path path2 = Files.createTempFile("fstest2", ".tmp");
        // Ensure they are deleted after the JVM exits
        path1.toFile().deleteOnExit();
        path2.toFile().deleteOnExit();

        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(path1.toFile(), path2.toFile());
            assertTrue("Two temporary files created on the same filesystem should be on the same file store", sameStore);
        } catch (RolloverFailure rf) {
            fail("Unexpected RolloverFailure for existing files: " + rf.getMessage());
        }

        // ----- negative case: one of the files does not exist -----
        File nonExistent = new File("nonexistent_" + System.nanoTime());
        assertFalse("The file should not exist before the test", nonExistent.exists());

        try {
            FileStoreUtil.areOnSameFileStore(path1.toFile(), nonExistent);
            fail("Expected an IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException expected) {
            // Expected path – verify that the exception message mentions the missing file
            assertNotNull("Exception message should not be null", expected.getMessage());
            assertTrue("Exception message should contain the missing file name",
                    expected.getMessage().contains(nonExistent.getName()));
        } catch (RolloverFailure unexpected) {
            fail("Expected IllegalArgumentException, but got RolloverFailure: " + unexpected.getMessage());
        }
    }
}
