package ch.qos.logback.core.property;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 * The test verifies that the path is stored correctly (including variable substitution)
 * and that the resulting property value reflects the existence of the file.
 *
 * The original test failed because {@link FileExistsPropertyDefiner} only evaluates the
 * file‑existence check when its {@code start()} method is invoked.  Re‑using the same
 * instance after the underlying file has been deleted therefore returned the stale
 * result.  The fixed test now calls {@code start()} after each {@code setPath(...)} call,
 * ensuring the property value is recomputed.
 */
public class FileExistsPropertyDefiner_setPath_2_STest {

    @Test
    public void testSetPath() throws IOException {
        // ----- 1. ordinary absolute path -----
        Path tempFile = Files.createTempFile("logback-test", ".tmp");
        try {
            FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
            definer.setContext(new ContextBase());

            // set the path to the existing temporary file and evaluate
            definer.setPath(tempFile.toString());
            definer.start();                     // <-- evaluate
            assertEquals("true", definer.getPropertyValue());

            // delete the file and verify that the property becomes "false"
            Files.deleteIfExists(tempFile);
            definer.setPath(tempFile.toString());
            definer.start();                     // <-- re‑evaluate
            assertEquals("false", definer.getPropertyValue());
        } finally {
            // ensure the temp file is removed in case the test fails before deletion
            Files.deleteIfExists(tempFile);
        }

        // ----- 2. variable substitution -----
        // create a new temporary file for the substitution test
        Path substFile = Files.createTempFile("logback-subst", ".tmp");
        try {
            FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
            ContextBase ctx = new ContextBase();
            // expose a property that can be referenced in the path
            ctx.putProperty("myPath", substFile.toString());
            definer.setContext(ctx);

            // use the ${myPath} placeholder – file exists, expect "true"
            definer.setPath("${myPath}");
            definer.start();                     // <-- evaluate
            assertEquals("true", definer.getPropertyValue());

            // remove the file and verify that the substituted path now yields "false"
            Files.deleteIfExists(substFile);
            definer.setPath("${myPath}");
            definer.start();                     // <-- re‑evaluate
            assertEquals("false", definer.getPropertyValue());
        } finally {
            Files.deleteIfExists(substFile);
        }
    }
}
