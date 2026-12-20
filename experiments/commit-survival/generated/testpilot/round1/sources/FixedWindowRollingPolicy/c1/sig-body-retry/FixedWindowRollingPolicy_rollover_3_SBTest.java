package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_rollover_3_SBTest {

    /**
     * Helper that sets a field (even if it is declared in a superclass) via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                java.lang.reflect.Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass(); // continue searching up the hierarchy
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
    }

    @Test
    public void testRollover() throws Exception {
        // ----- set up a temporary directory with three files -----
        Path tempDir = Files.createTempDirectory("fwrp-test");
        tempDir.toFile().deleteOnExit();

        // active log file (the one that will be rolled over)
        File activeFile = new File(tempDir.toFile(), "active.log");
        Files.write(activeFile.toPath(), "ACTIVE".getBytes());
        activeFile.deleteOnExit();

        // file that represents index 1 (minIndex)
        File index1File = new File(tempDir.toFile(), "log.1");
        Files.write(index1File.toPath(), "INDEX1".getBytes());
        index1File.deleteOnExit();

        // file that represents index 2 (maxIndex) – it should be deleted first
        File index2File = new File(tempDir.toFile(), "log.2");
        Files.write(index2File.toPath(), "INDEX2".getBytes());
        index2File.deleteOnExit();

        // ----- mock the FileNamePattern so that convertInt(i) returns the proper path -----
        FileNamePattern fileNamePattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(fileNamePattern.convertInt(1)).thenReturn(index1File.getAbsolutePath());
        Mockito.when(fileNamePattern.convertInt(2)).thenReturn(index2File.getAbsolutePath());

        // ----- create the policy and inject all collaborators -----
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // use the real RenameUtil (it will actually rename the files on disk)
        RenameUtil renameUtil = new RenameUtil();

        // compressor is not used for CompressionMode.NONE, but we still provide a mock
        Compressor compressor = Mockito.mock(Compressor.class);

        // inject via reflection (all fields are package‑private or protected in the original class)
        setField(policy, "fileNamePattern", fileNamePattern);
        setField(policy, "util", renameUtil);
        setField(policy, "compressor", compressor);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "maxIndex", 2);
        setField(policy, "minIndex", 1);
        setField(policy, "activeFileName", activeFile.getAbsolutePath());

        // ----- invoke the method under test -----
        policy.rollover();

        // ----- verify the expected file system state -----
        // index2 should now contain the former content of index1
        assertTrue("log.2 should exist after rollover", index2File.exists());
        assertEquals("INDEX1", new String(Files.readAllBytes(index2File.toPath())));

        // index1 should now contain the former content of the active file
        assertTrue("log.1 should exist after rollover", index1File.exists());
        assertEquals("ACTIVE", new String(Files.readAllBytes(index1File.toPath())));

        // the original active file must have been renamed (i.e., no longer exists)
        assertFalse("active.log should have been renamed away", activeFile.exists());
    }
}
