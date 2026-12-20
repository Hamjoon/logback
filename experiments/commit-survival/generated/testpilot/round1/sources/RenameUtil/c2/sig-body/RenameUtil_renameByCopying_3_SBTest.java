package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests {@link RenameUtil#renameByCopying(String, String)}.
 *
 * The test creates a real temporary source file, invokes the method and then
 * verifies that the target file contains the same data while the source file
 * has been removed.  It also checks that no warning is emitted when the delete
 * succeeds.
 */
public class RenameUtil_renameByCopying_3_SBTest {

    /**
     * A {@link RenameUtil} that records any warning messages instead of sending
     * them to a logger.  This allows the test to assert that no warning was
     * generated during a successful rename‑by‑copy operation.
     */
    private static class TestableRenameUtil extends RenameUtil {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    @Test
    public void testRenameByCopying() throws IOException, RolloverFailure {
        // --------------------------------------------------------------------
        // 1. Set up a temporary directory with a source file containing known data.
        // --------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        tempDir.toFile().deleteOnExit();

        Path srcPath = tempDir.resolve("source.txt");
        String originalContent = "Logback test content – 12345";
        Files.write(srcPath, originalContent.getBytes(StandardCharsets.UTF_8));
        srcPath.toFile().deleteOnExit(); // in case the test fails before rename

        // Target path (does not exist yet)
        Path targetPath = tempDir.resolve("target.txt");
        targetPath.toFile().deleteOnExit();

        // --------------------------------------------------------------------
        // 2. Create the RenameUtil instance under test.
        // --------------------------------------------------------------------
        TestableRenameUtil renameUtil = new TestableRenameUtil();

        // Provide a dummy Context so that ContextAwareBase does not NPE.
        // The context is not used by renameByCopying itself.
        renameUtil.setContext(Mockito.mock(Context.class));

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        renameUtil.renameByCopying(srcPath.toString(), targetPath.toString());

        // --------------------------------------------------------------------
        // 4. Verify that the target file exists and contains the same data.
        // --------------------------------------------------------------------
        assertTrue("Target file should exist after renameByCopying", Files.isRegularFile(targetPath));
        String copiedContent = new String(Files.readAllBytes(targetPath), StandardCharsets.UTF_8);
        assertEquals("Target file must contain the original content", originalContent, copiedContent);

        // --------------------------------------------------------------------
        // 5. Verify that the source file has been deleted.
        // --------------------------------------------------------------------
        assertFalse("Source file should be deleted after renameByCopying", Files.exists(srcPath));

        // --------------------------------------------------------------------
        // 6. Verify that no warning was emitted.
        // --------------------------------------------------------------------
        assertTrue("No warnings should be recorded when delete succeeds", renameUtil.getWarnings().isEmpty());
    }
}
