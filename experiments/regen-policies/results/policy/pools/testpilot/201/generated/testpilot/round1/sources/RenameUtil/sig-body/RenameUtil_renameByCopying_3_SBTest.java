package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_renameByCopying_3_SBTest {

    @Test
    public void testRenameByCopying() throws IOException, RolloverFailure {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // source file with known content
            Path srcPath = tempDir.resolve("source.txt");
            String originalContent = "Logback test content";
            Files.write(srcPath, originalContent.getBytes(StandardCharsets.UTF_8));

            // target file path (does not exist yet)
            Path targetPath = tempDir.resolve("target.txt");

            // instantiate RenameUtil and inject a mock Context (required by ContextAwareBase)
            RenameUtil renameUtil = new RenameUtil();
            Context mockContext = Mockito.mock(Context.class);
            renameUtil.setContext(mockContext);

            // ----- act -----------------------------------------------------------
            renameUtil.renameByCopying(srcPath.toString(), targetPath.toString());

            // ----- assert --------------------------------------------------------
            // target file must exist and contain the same data
            assertTrue("Target file should exist after renameByCopying", Files.isRegularFile(targetPath));
            String copiedContent = new String(Files.readAllBytes(targetPath), StandardCharsets.UTF_8);
            assertEquals("Content of the target file must match the source", originalContent, copiedContent);

            // source file must have been deleted
            assertFalse("Source file should be deleted after renameByCopying", Files.exists(srcPath));
        } finally {
            // clean up any leftover files (in case of test failure)
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
