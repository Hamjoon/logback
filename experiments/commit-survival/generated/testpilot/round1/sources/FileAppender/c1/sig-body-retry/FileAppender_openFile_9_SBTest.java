package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.util.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@code openFile(String)} method of {@link FileAppender}.
 * The test verifies that missing parent directories are created,
 * that a {@link ResilientFileOutputStream} is installed as the
 * appender's output stream, and that no error status is recorded.
 */
public class FileAppender_openFile_9_SBTest {

    @Test
    public void testOpenFile() throws IOException {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary nested directory that does not yet exist.
        // -----------------------------------------------------------------
        Path tempRoot = Files.createTempDirectory("logback-test");
        Path nestedDir = tempRoot.resolve("level1/level2/level3");
        Path logFile   = nestedDir.resolve("app.log");

        // sanity check – the directory hierarchy must be absent before the call
        assertFalse(Files.exists(nestedDir));

        // -----------------------------------------------------------------
        // 2. Build a minimal, fully‑initialised FileAppender instance.
        // -----------------------------------------------------------------
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());

        // The parent class (OutputStreamAppender) requires an encoder.
        // A no‑op encoder is sufficient for this test.
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }
        });
        encoder.setContext(appender.getContext());
        encoder.start();

        appender.setEncoder(encoder);
        appender.start();

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        appender.openFile(logFile.toString());

        // -----------------------------------------------------------------
        // 4. Verify expectations.
        // -----------------------------------------------------------------
        // a) Parent directories must have been created.
        assertTrue("Parent directories should be created", Files.isDirectory(nestedDir));

        // b) The output stream installed by openFile must be a ResilientFileOutputStream.
        assertThat(appender.getOutputStream(), instanceOf(ResilientFileOutputStream.class));

        // c) No error status should have been added (the status manager should be empty).
        assertEquals("No error status should be recorded",
                0, appender.getStatusManager().getCount());

        // -----------------------------------------------------------------
        // 5. Clean up resources.
        // -----------------------------------------------------------------
        appender.stop();

        // Delete the temporary files and directories.
        Files.deleteIfExists(logFile);
        Files.walk(tempRoot)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}
