package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Tests for {@link RenameUtil#renameByCopying(String, String)}.
 */
public class RenameUtil_renameByCopying_3_SBTest {

    @Test
    public void testRenameByCopying() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        tempDir.toFile().deleteOnExit();

        // source file with known content
        Path srcPath = tempDir.resolve("source.txt");
        byte[] originalContent = "Logback test content".getBytes("UTF-8");
        Files.write(srcPath, originalContent, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        srcPath.toFile().deleteOnExit();

        // target file path (does not exist yet)
        Path targetPath = tempDir.resolve("target.txt");
        targetPath.toFile().deleteOnExit();

        // instantiate RenameUtil and give it a real Context (needed for FileUtil)
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.setContext(new ContextBase());

        // ----- act -----------------------------------------------------------
        renameUtil.renameByCopying(srcPath.toString(), targetPath.toString());

        // ----- assert --------------------------------------------------------
        // source file should be deleted
        assertFalse("Source file should be deleted after renameByCopying", Files.exists(srcPath));

        // target file should exist
        assertTrue("Target file should exist after renameByCopying", Files.exists(targetPath));

        // content of target file must match original content
        byte[] copiedContent = Files.readAllBytes(targetPath);
        assertArrayEquals("Target file content must be identical to source file content",
                originalContent, copiedContent);
    }
}
