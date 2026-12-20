package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FixedWindowRollingPolicy_rollover_3_SBTest {

    @Test
    public void testRollover() throws Exception {
        // ----- set up a temporary directory -----
        Path tempDirPath = Files.createTempDirectory("logback-test");
        File tempDir = tempDirPath.toFile();
        tempDir.deleteOnExit();

        // ----- create dummy files that the policy will manipulate -----
        // oldest file (maxIndex) that should be deleted
        File oldest = new File(tempDir, "log.2");
        assertTrue("could not create oldest file", oldest.createNewFile());
        oldest.deleteOnExit();

        // file that will be shifted from index 1 to index 2
        File middle = new File(tempDir, "log.1");
        assertTrue("could not create middle file", middle.createNewFile());
        middle.deleteOnExit();

        // the active log file that will be moved to index 1
        File active = new File(tempDir, "log.active");
        assertTrue("could not create active file", active.createNewFile());
        active.deleteOnExit();

        // ----- configure the FixedWindowRollingPolicy -----
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // minimal context to satisfy internal checks (not used in this test)
        policy.setContext(new ch.qos.logback.core.ContextBase());

        // pattern that resolves to the files we just created
        String pattern = new File(tempDir, "log.%i").getAbsolutePath();
        policy.setFileNamePattern(pattern);
        policy.setMaxIndex(2);
        policy.setMinIndex(1);
        // default compression mode is NONE, so we don't need to set it explicitly

        // mock a RollingFileAppender to provide the active file name
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> mockAppender = mock(RollingFileAppender.class);
        when(mockAppender.getFile()).thenReturn(active.getAbsolutePath());
        policy.setParent(mockAppender);

        // mock collaborators
        RenameUtil mockUtil = Mockito.mock(RenameUtil.class);
        Compressor mockCompressor = Mockito.mock(Compressor.class);
        policy.util = mockUtil;
        policy.compressor = mockCompressor;

        // start the policy (required before rollover)
        policy.start();

        // ----- invoke the method under test -----
        policy.rollover();

        // ----- verify the expected side‑effects -----
        // the oldest file should have been deleted
        assertFalse("oldest file should be deleted", oldest.exists());

        // verify rename calls (order is not important for the mock verification)
        verify(mockUtil).rename(middle.getAbsolutePath(),
                new FileNamePattern(pattern, null).convertInt(2));
        verify(mockUtil).rename(active.getAbsolutePath(),
                new FileNamePattern(pattern, null).convertInt(1));

        // no compression should have been performed
        verifyNoInteractions(mockCompressor);
    }
}
