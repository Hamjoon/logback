package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.InOrder;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FixedWindowRollingPolicy_rollover_3_SBTest {

    @Test
    public void testRollover() throws Exception {
        // ----- set up temporary directory and files -----
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "fwrp_test_" + System.nanoTime());
        assertTrue(tempDir.mkdir());

        // file name pattern mock will return files inside tempDir
        FileNamePattern fileNamePattern = mock(FileNamePattern.class);
        for (int i = 0; i <= 2; i++) {
            when(fileNamePattern.convertInt(i))
                    .thenReturn(new File(tempDir, "log." + i + ".log").getAbsolutePath());
        }

        // create dummy files for index 0 and 1 (they exist before rollover)
        File file0 = new File(tempDir, "log.0.log");
        File file1 = new File(tempDir, "log.1.log");
        assertTrue(file0.createNewFile());
        assertTrue(file1.createNewFile());

        // active file (the file that is currently being logged to)
        File activeFile = new File(tempDir, "log.active.log");
        assertTrue(activeFile.createNewFile());

        // ----- mock collaborators -----
        RenameUtil renameUtil = mock(RenameUtil.class);
        Compressor compressor = mock(Compressor.class); // not used for NONE mode

        // ----- instantiate policy and inject fields via reflection -----
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        setField(policy, "fileNamePattern", fileNamePattern);
        setField(policy, "maxIndex", 2);
        setField(policy, "minIndex", 0);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "compressor", compressor);
        setField(policy, "util", renameUtil);
        setField(policy, "activeFileName", activeFile.getAbsolutePath());
        // zipEntryFileNamePattern is not used for NONE mode, but set to avoid NPE
        setField(policy, "zipEntryFileNamePattern", mock(FileNamePattern.class));

        // ----- invoke rollover -----
        policy.rollover();

        // ----- verify rename order and arguments -----
        InOrder inOrder = inOrder(renameUtil);
        // 1 -> 2
        inOrder.verify(renameUtil).rename(
                fileNamePattern.convertInt(1),
                fileNamePattern.convertInt(2));
        // 0 -> 1
        inOrder.verify(renameUtil).rename(
                fileNamePattern.convertInt(0),
                fileNamePattern.convertInt(1));
        // active -> 0
        inOrder.verify(renameUtil).rename(
                activeFile.getAbsolutePath(),
                fileNamePattern.convertInt(0));

        // No compression should have been invoked
        verifyNoInteractions(compressor);

        // ----- clean up -----
        for (File f : tempDir.listFiles()) {
            f.delete();
        }
        tempDir.delete();
    }

    /**
     * Utility to set a (possibly private) field via reflection.
     * This version walks the class hierarchy so that fields declared in super‑classes
     * are also found (e.g. {@code fileNamePattern} in {@code FixedWindowRollingPolicy}
     * is declared in a parent class in some Logback versions).
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException(
                    "Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        field.set(target, value);
    }
}
