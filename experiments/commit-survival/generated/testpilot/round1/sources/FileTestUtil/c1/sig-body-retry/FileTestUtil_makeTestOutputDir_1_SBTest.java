package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileTestUtil#makeTestOutputDir()}.
 *
 * This version no longer depends on {@code ch.qos.logback.core.CoreTestConstants}.
 * Instead it injects the required values directly into {@link FileTestUtil}
 * via reflection.
 */
public class FileTestUtil_makeTestOutputDir_1_SBTest {

    @Test
    public void testMakeTestOutputDir() throws Exception {
        // -------------------------------------------------
        // 1. Happy path – the target directory exists and the
        //    output directory is created.
        // -------------------------------------------------
        Path tempTarget = Files.createTempDirectory("logback-test-target");
        Path outputDir = tempTarget.resolve("test-output");

        // inject the temporary paths into FileTestUtil
        setStaticFinalField(FileTestUtil.class, "TARGET_DIR", tempTarget.toString());
        setStaticFinalField(FileTestUtil.class, "OUTPUT_DIR_PREFIX", outputDir.toString());

        // pre‑condition: output directory must not exist
        assertFalse("Output dir should not exist before the call", outputDir.toFile().exists());

        // invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // post‑condition: output directory must now exist and be a directory
        assertTrue("Output dir should have been created", outputDir.toFile().exists());
        assertTrue("Output dir should be a directory", outputDir.toFile().isDirectory());

        // -------------------------------------------------
        // 2. Failure path – the target directory does NOT exist.
        // -------------------------------------------------
        Path nonExistingTarget = tempTarget.resolve("non‑existent");
        setStaticFinalField(FileTestUtil.class, "TARGET_DIR", nonExistingTarget.toString());
        // keep the same output dir path (it does not matter for this branch)
        setStaticFinalField(FileTestUtil.class, "OUTPUT_DIR_PREFIX", outputDir.toString());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because the target directory does not exist");
        } catch (IllegalStateException e) {
            // the exception message must contain the (now wrong) target dir value
            assertThat(e.getMessage(), Matchers.containsString(nonExistingTarget.toString()));
        } finally {
            // clean up temporary files/directories
            deleteRecursively(tempTarget.toFile());
        }
    }

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------

    /**
     * Uses reflection to replace the value of a static final field.
     */
    private static void setStaticFinalField(Class<?> clazz, String fieldName, String newValue)
            throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove the final modifier (required for JDK 12+ as well)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, newValue);
    }

    /**
     * Recursively deletes a file/directory tree.
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
