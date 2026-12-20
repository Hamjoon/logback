package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class RenameUtil_areOnDifferentVolumes_2_STest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal case – two temporary files that reside on the same volume.
        //    The method should return false.
        // -----------------------------------------------------------------
        File src = File.createTempFile("src", ".log");
        File target = File.createTempFile("target", ".log");
        try {
            boolean sameVolume = RenameUtil.areOnDifferentVolumes(src, target);
            assertFalse("Files on the same volume must return false", sameVolume);
        } finally {
            // clean‑up
            src.delete();
            target.delete();
        }

        // -----------------------------------------------------------------
        // 2) Error case – simulate an IOException while obtaining the
        //    canonical file. The method must wrap the IOException in a
        //    RolloverFailure.
        // -----------------------------------------------------------------
        File srcMock = Mockito.mock(File.class);
        File targetMock = Mockito.mock(File.class);
        Mockito.when(srcMock.getCanonicalFile()).thenThrow(new IOException("simulated I/O error"));
        Mockito.when(targetMock.getCanonicalFile()).thenReturn(targetMock); // not used, just to avoid NPE

        try {
            RenameUtil.areOnDifferentVolumes(srcMock, targetMock);
            fail("Expected a RolloverFailure because getCanonicalFile() threw IOException");
        } catch (RolloverFailure e) {
            // Verify that the cause is the original IOException
            assertThat(e.getCause(), Matchers.instanceOf(IOException.class));
            assertThat(e.getMessage(), Matchers.containsString("Failed to determine"));
        }
    }
}
