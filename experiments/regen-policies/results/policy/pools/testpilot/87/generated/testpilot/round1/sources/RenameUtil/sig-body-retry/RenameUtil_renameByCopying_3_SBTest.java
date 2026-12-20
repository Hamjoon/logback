package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.Context;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link RenameUtil#renameByCopying(String, String)}.
 */
public class RenameUtil_renameByCopying_3_SBTest {

    @Test
    public void testRenameByCopying() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory for the test files
        File tempDir = Files.createTempDirectory("renameUtilTest").toFile();
        tempDir.deleteOnExit();

        // source file with known content
        File src = new File(tempDir, "source.txt");
        try (FileWriter fw = new FileWriter(src)) {
            fw.write("Logback test content");
        }
        src.deleteOnExit();

        // target file path (does not exist yet)
        File target = new File(tempDir, "target.txt");
        target.deleteOnExit();

        // create RenameUtil instance with a mocked Context (required by ContextAwareBase)
        RenameUtil renameUtil = new RenameUtil();
        Context mockContext = Mockito.mock(Context.class);
        renameUtil.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // ----- assert --------------------------------------------------------
        // source file should have been deleted
        assertFalse("Source file should be deleted after renameByCopying", src.exists());

        // target file should exist
        assertTrue("Target file should exist after renameByCopying", target.exists());

        // content of target file should match original content
        String targetContent = new String(Files.readAllBytes(target.toPath()), StandardCharsets.UTF_8);
        assertEquals("Target file content must match source file content", "Logback test content", targetContent);
    }
}
