package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_STest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // Create an instance of RenameUtil because the method is non‑static
        RenameUtil renameUtil = new RenameUtil();

        // ---------- same volume (same drive letter) ----------
        File srcSame = Mockito.mock(File.class);
        File tgtSame = Mockito.mock(File.class);
        Mockito.when(srcSame.getCanonicalPath()).thenReturn("C:\\src\\log.txt");
        Mockito.when(tgtSame.getCanonicalPath()).thenReturn("C:\\tgt\\log.txt");
        assertFalse("Files on the same drive should not be reported as on different volumes",
                renameUtil.areOnDifferentVolumes(srcSame, tgtSame));

        // ---------- different volume (different drive letters) ----------
        File srcDiff = Mockito.mock(File.class);
        File tgtDiff = Mockito.mock(File.class);
        Mockito.when(srcDiff.getCanonicalPath()).thenReturn("C:\\src\\log.txt");
        Mockito.when(tgtDiff.getCanonicalPath()).thenReturn("D:\\tgt\\log.txt");

        if (File.separatorChar == '\\') {
            // Windows – the implementation distinguishes drives
            assertTrue("Files on different drives should be reported as on different volumes",
                    renameUtil.areOnDifferentVolumes(srcDiff, tgtDiff));
        } else {
            // Unix – the implementation cannot distinguish volumes, it returns false
            assertFalse("On non‑Windows platforms the method returns false for different drives",
                    renameUtil.areOnDifferentVolumes(srcDiff, tgtDiff));
        }

        // ---------- exception handling ----------
        File srcEx = Mockito.mock(File.class);
        File tgtEx = Mockito.mock(File.class);
        Mockito.when(srcEx.getCanonicalPath()).thenThrow(new IOException("forced I/O error"));
        Mockito.when(tgtEx.getCanonicalPath()).thenReturn("C:\\tgt\\log.txt");

        try {
            renameUtil.areOnDifferentVolumes(srcEx, tgtEx);
            fail("Expected RolloverFailure when getCanonicalPath throws IOException");
        } catch (RolloverFailure e) {
            // expected – verify the cause is the original IOException
            assertTrue(e.getCause() instanceof IOException);
        }
    }
}
