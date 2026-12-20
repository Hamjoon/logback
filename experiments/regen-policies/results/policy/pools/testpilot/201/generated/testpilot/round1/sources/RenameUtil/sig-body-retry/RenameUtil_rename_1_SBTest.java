package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;   // <-- added import

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class RenameUtil_rename_1_SBTest {

    @Test
    public void testRename() throws Exception {
        // Prepare a RenameUtil with a dummy context (required for logging)
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.setContext(new ContextBase());

        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameTest");
        try {
            // -------------------------------------------------
            // 1. Successful rename when source exists
            // -------------------------------------------------
            Path src = Files.createFile(tempDir.resolve("src.txt"));
            Files.write(src, "hello".getBytes(StandardCharsets.UTF_8), StandardOpenOption.WRITE);
            Path target = tempDir.resolve("target.txt");

            renameUtil.rename(src.toString(), target.toString());

            assertFalse("Source file should be removed after rename", Files.exists(src));
            assertTrue("Target file should exist after rename", Files.exists(target));
            assertEquals("File content must be preserved",
                    "hello",
                    new String(Files.readAllBytes(target), StandardCharsets.UTF_8));

            // -------------------------------------------------
            // 2. No‑op when source and target are identical
            // -------------------------------------------------
            // Should simply return without throwing
            renameUtil.rename(target.toString(), target.toString());

            // -------------------------------------------------
            // 3. Failure when source does not exist
            // -------------------------------------------------
            Path nonExisting = tempDir.resolve("doesNotExist.txt");
            try {
                renameUtil.rename(nonExisting.toString(),
                        tempDir.resolve("new.txt").toString());
                fail("Expected RolloverFailure for a non‑existent source file");
            } catch (RolloverFailure e) {
                assertThat(e.getMessage(), Matchers.containsString("does not exist"));
            }
        } finally {
            // Clean up the temporary directory and its contents
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (Exception ignored) {
                        }
                    });
        }
    }
}
