package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RenameUtil_rename_1_SBTest {

    @Test
    public void testRename() throws IOException, RolloverFailure {
        // ----- set up a temporary directory -----
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // ----- normal rename scenario -----
            File src = new File(tempDir.toFile(), "src.txt");
            File target = new File(tempDir.toFile(), "target.txt");
            Files.write(src.toPath(), "logback".getBytes(StandardCharsets.UTF_8));

            RenameUtil renameUtil = new RenameUtil();
            renameUtil.setContext(new ContextBase());

            // perform rename
            renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

            // verify rename succeeded
            assertTrue("Target file should exist after rename", target.exists());
            assertFalse("Source file should no longer exist after rename", src.exists());
            assertEquals("File content must be preserved",
                    "logback",
                    new String(Files.readAllBytes(target.toPath()), StandardCharsets.UTF_8));

            // ----- same‑source‑and‑target scenario (warning path) -----
            // Use a spy so we can verify that addWarn was invoked
            RenameUtil spyRenameUtil = Mockito.spy(new RenameUtil());
            spyRenameUtil.setContext(new ContextBase());

            // call rename with identical src and target
            spyRenameUtil.rename(target.getAbsolutePath(), target.getAbsolutePath());

            // verify that a warning containing the expected message was logged
            verify(spyRenameUtil, atLeastOnce()).addWarn(
                    argThat(msg -> msg != null && msg.contains("Source and target files are the same")));

        } finally {
            // clean up the temporary directory recursively
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
