package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link FileAppender#openFile(String)} method.
 */
public class FileAppender_openFile_9_SBDTest {

    @Test
    public void testOpenFile() throws IOException {
        // ---------- happy path -------------------------------------------------
        // create a temporary directory that will be automatically cleaned up
        Path tempDir = Files.createTempDirectory("faTest");
        try {
            // a nested file whose parent directory does not yet exist
            File goodFile = new File(tempDir.toFile(), "subdir/log.txt");

            // configure a real FileAppender
            FileAppender<Object> appender = new FileAppender<>();
            appender.setContext(new ContextBase());

            // invoke the method under test
            appender.openFile(goodFile.getAbsolutePath());

            // the parent directory must have been created
            assertTrue("Parent directory should exist", goodFile.getParentFile().exists());

            // the file itself must have been created by ResilientFileOutputStream
            assertTrue("Log file should exist after openFile", goodFile.exists());

            // the output stream set on the appender must be a ResilientFileOutputStream
            assertThat(appender.getOutputStream(),
                    Matchers.instanceOf(ResilientFileOutputStream.class));
        } finally {
            // clean up the temporary directory recursively
            deleteRecursively(tempDir.toFile());
        }

        // ---------- error path -------------------------------------------------
        // create a file that will act as a *bad* parent (i.e., a file, not a directory)
        Path tempDir2 = Files.createTempDirectory("faTestError");
        try {
            File badParent = new File(tempDir2.toFile(), "badParent");
            assertTrue("Unable to create a regular file to act as bad parent", badParent.createNewFile());

            // the file we will try to open has a parent that is a regular file
            File badFile = new File(badParent, "log.txt");

            // spy on a new FileAppender to capture the call to addError(...)
            FileAppender<Object> spyAppender = Mockito.spy(new FileAppender<>());
            spyAppender.setContext(new ContextBase());

            // this call should fail to create parent directories and therefore log an error
            spyAppender.openFile(badFile.getAbsolutePath());

            // verify that addError was invoked with a message containing the expected text
            Mockito.verify(spyAppender).addError(Mockito.contains(
                    "Failed to create parent directories for [" + badParent.getAbsolutePath()));
        } finally {
            deleteRecursively(tempDir2.toFile());
        }
    }

    /** Utility method to delete a directory tree. */
    private static void deleteRecursively(File file) {
        if (file == null) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
