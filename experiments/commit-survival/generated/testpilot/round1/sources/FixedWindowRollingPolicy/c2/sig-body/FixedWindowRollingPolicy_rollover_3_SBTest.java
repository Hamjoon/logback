package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FixedWindowRollingPolicy_rollover_3_SBTest {

    @Test
    public void testRollover() throws Exception {
        // ---------- set up temporary directory ----------
        Path tmpDir = Files.createTempDirectory("fwrp-test");
        tmpDir.toFile().deleteOnExit();

        // ---------- mock collaborators ----------
        RenameUtil mockUtil = mock(RenameUtil.class);
        Compressor mockCompressor = mock(Compressor.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);

        // ---------- define indices ----------
        int minIndex = 1;
        int maxIndex = 3;

        // ---------- stub pattern conversion ----------
        for (int i = minIndex; i <= maxIndex; i++) {
            String fileName = tmpDir.resolve("file" + i + ".log").toString();
            when(mockPattern.convertInt(i)).thenReturn(fileName);
        }
        // also stub for the active file name (index 0 is not used by the pattern)
        String activeFile = tmpDir.resolve("active.log").toString();
        // ---------- create real files ----------
        // create files for indices 1 and 2 (they exist and must be renamed)
        Files.createFile(tmpDir.resolve("file1.log"));
        Files.createFile(tmpDir.resolve("file2.log"));
        // create file for maxIndex (3) – this one must be deleted before renaming
        Files.createFile(tmpDir.resolve("file3.log"));
        // create the active log file
        Files.createFile(tmpDir.resolve("active.log"));

        // ---------- instantiate policy ----------
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // ---------- inject private fields via reflection ----------
        setField(policy, "fileNamePattern", mockPattern);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "compressor", mockCompressor);
        setField(policy, "util", mockUtil);
        setField(policy, "minIndex", minIndex);
        setField(policy, "maxIndex", maxIndex);
        // the active file name is stored in the superclass (ContextAwareBase) via a protected field
        // FixedWindowRollingPolicy has a protected method getActiveFileName(); we set the underlying field.
        setField(policy, "activeFileName", activeFile);

        // ---------- invoke rollover ----------
        policy.rollover();

        // ---------- verify deletion of the oldest file ----------
        assertFalse("Oldest file (maxIndex) should be deleted", new File(tmpDir.resolve("file3.log").toString()).exists());

        // ---------- verify rename operations ----------
        // Expected rename order: file2 -> file3, file1 -> file2, active -> file1
        ArgumentCaptor<String> srcCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> destCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockUtil, times(3)).rename(srcCaptor.capture(), destCaptor.capture());

        // capture the calls in the order they were made
        assertEquals(activeFile, srcCaptor.getAllValues().get(0));
        assertEquals(tmpDir.resolve("file1.log").toString(), destCaptor.getAllValues().get(0));

        assertEquals(tmpDir.resolve("file1.log").toString(), srcCaptor.getAllValues().get(1));
        assertEquals(tmpDir.resolve("file2.log").toString(), destCaptor.getAllValues().get(1));

        assertEquals(tmpDir.resolve("file2.log").toString(), srcCaptor.getAllValues().get(2));
        assertEquals(tmpDir.resolve("file3.log").toString(), destCaptor.getAllValues().get(2));

        // ---------- verify compressor was not used ----------
        verifyNoInteractions(mockCompressor);
    }

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new IllegalArgumentException("Field " + fieldName + " not found on " + target);
        }
        f.setAccessible(true);
        f.set(target, value);
    }
}
