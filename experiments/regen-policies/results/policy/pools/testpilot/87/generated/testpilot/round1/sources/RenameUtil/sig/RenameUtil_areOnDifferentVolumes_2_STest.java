package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_STest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // Create two temporary files – they will reside on the same filesystem/volume.
        File src = File.createTempFile("src", ".log");
        src.deleteOnExit();
        File target = File.createTempFile("target", ".log");
        target.deleteOnExit();

        // The method should report that they are *not* on different volumes.
        boolean different = RenameUtil.areOnDifferentVolumes(src, target);
        assertFalse("Two files created in the same temporary directory must be on the same volume", different);

        // Also verify that passing the same file for both arguments yields false.
        boolean sameFile = RenameUtil.areOnDifferentVolumes(src, src);
        assertFalse("The same file compared with itself must not be considered on different volumes", sameFile);
    }
}
