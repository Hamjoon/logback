package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_rollover_3_STest {

    @Test
    public void testRollover() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory that will hold the log files.
        // -----------------------------------------------------------------
        Path tempDirPath = Files.createTempDirectory("fwrp-test-");
        File tempDir = tempDirPath.toFile();
        tempDir.deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create the files that simulate a pre‑existing rolling state:
        //    - active file   : test.log
        //    - rolled files : test.1.log, test.2.log
        // -----------------------------------------------------------------
        File activeFile = new File(tempDir, "test.log");
        File file1 = new File(tempDir, "test.1.log");
        File file2 = new File(tempDir, "test.2.log");

        // create the files on disk
        assertTrue(activeFile.createNewFile());
        assertTrue(file1.createNewFile());
        assertTrue(file2.createNewFile());

        // write a tiny marker into each file so we can later verify that the
        // content moved with the rename (the content itself is not important,
        // we only need the files to exist).
        Files.write(activeFile.toPath(), "active".getBytes());
        Files.write(file1.toPath(), "file1".getBytes());
        Files.write(file2.toPath(), "file2".getBytes());

        // -----------------------------------------------------------------
        // 3. Configure the FixedWindowRollingPolicy.
        // -----------------------------------------------------------------
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());

        // pattern "test.%i.log" – %i will be replaced by the index.
        policy.setFileNamePattern("test.%i.log");

        // we want a max index of 3 (so after rollover we expect test.3.log)
        policy.setMaxIndex(3);

        // tell the policy where the active file lives.
        // The public API of FixedWindowRollingPolicy in the version used by the
        // kata does not expose a setter for the active file name, therefore we
        // set the private field via reflection.
        setActiveFileNameViaReflection(policy, activeFile.getAbsolutePath());

        // start the policy – this validates the configuration
        policy.start();
        assertTrue("Policy should have started successfully", policy.isStarted());

        // -----------------------------------------------------------------
        // 4. Perform the rollover.
        // -----------------------------------------------------------------
        policy.rollover();

        // -----------------------------------------------------------------
        // 5. Verify the expected file layout after rollover.
        // -----------------------------------------------------------------
        File rolled3 = new File(tempDir, "test.3.log");
        File rolled2 = new File(tempDir, "test.2.log");
        File rolled1 = new File(tempDir, "test.1.log");

        // test.3.log should now contain the former contents of test.2.log
        assertTrue("test.3.log must exist", rolled3.exists());
        assertEquals("file2", new String(Files.readAllBytes(rolled3.toPath())));

        // test.2.log should now contain the former contents of test.1.log
        assertTrue("test.2.log must exist", rolled2.exists());
        assertEquals("file1", new String(Files.readAllBytes(rolled2.toPath())));

        // test.1.log should now contain the former contents of the active file
        assertTrue("test.1.log must exist", rolled1.exists());
        assertEquals("active", new String(Files.readAllBytes(rolled1.toPath())));

        // The original active file should have been renamed, therefore it must no longer exist.
        assertFalse("Original active file must be gone", activeFile.exists());

        // Clean‑up (in case the test runner does not delete the temp directory)
        rolled3.delete();
        rolled2.delete();
        rolled1.delete();
        tempDir.delete();
    }

    /**
     * Sets the {@code activeFileName} field of {@link FixedWindowRollingPolicy}
     * via reflection. This is required because the version of Logback used in
     * the kata does not expose a public {@code setActiveFileName(String)} method.
     */
    private static void setActiveFileNameViaReflection(FixedWindowRollingPolicy policy,
                                                       String activeFilePath) throws IOException {
        try {
            Field field = FixedWindowRollingPolicy.class.getDeclaredField("activeFileName");
            field.setAccessible(true);
            field.set(policy, activeFilePath);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IOException("Unable to set active file name on FixedWindowRollingPolicy", e);
        }
    }
}
