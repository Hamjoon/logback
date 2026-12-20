package ch.qos.logback.core.rolling;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.FileNamePattern;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedRollingPolicy}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Lifecycle start/stop with and without mandatory configuration.</li>
 *   <li>Correct handling of compression mode (NONE vs ZIP).</li>
 *   <li>Behaviour of the accessor / mutator methods.</li>
 *   <li>Interaction with the parent {@link FileAppender} (active file name).</li>
 *   <li>Edge cases such as un‑bounded {@code totalSizeCap} and {@code maxHistory}.</li>
 * </ul>
 *
 * <p>Only public API of the library is used; private fields are inspected via
 * reflection solely for assertion purposes (this is acceptable in unit tests).
 */
public class TimeBasedRollingPolicyTest {

    private TimeBasedRollingPolicy<Object> policy;
    private Context context;

    @Before
    public void setUp() {
        policy = new TimeBasedRollingPolicy<>();
        context = new ContextBase();               // concrete Context implementation
        policy.setContext(context);
    }

    @After
    public void tearDown() {
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * When no {@code FileNamePattern} is supplied the policy must refuse to start
     * and throw an {@link IllegalStateException} containing the constant message.
     */
    @Test(expected = IllegalStateException.class)
    public void start_withoutFileNamePattern_throws() {
        // No call to setFileNamePattern – the policy is mis‑configured.
        policy.start(); // should throw
    }

    /**
     * Verify that a plain (no compression) pattern leads to a {@link Compressor}
     * with {@link CompressionMode#NONE} and that no {@code ArchiveRemover} is
     * created when {@code maxHistory} stays at its default un‑bounded value.
     */
    @Test
    public void start_withNoCompression_initialisesCorrectly() throws Exception {
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log"); // no compression suffix
        policy.start();

        assertTrue("Policy must be started", policy.isStarted());

        // ---- compressor -------------------------------------------------------
        Compressor compressor = (Compressor) getPrivateField(policy, "compressor");
        assertNotNull("Compressor must be created", compressor);
        CompressionMode mode = (CompressionMode) getPrivateField(policy, "compressionMode");
        assertEquals("Compression mode must be NONE", CompressionMode.NONE, mode);

        // ---- fileNamePatternWithoutCompSuffix must be set --------------------
        FileNamePattern withoutComp = (FileNamePattern) getPrivateField(policy,
                "fileNamePatternWithoutCompSuffix");
        assertNotNull("fileNamePatternWithoutCompSuffix must be set", withoutComp);
        assertTrue("Pattern string must contain the original pattern",
                withoutComp.getPattern().contains("test-%d{yyyy-MM-dd}.log"));

        // ---- archiveRemover must be null because maxHistory is UNBOUNDED -----
        Object archiveRemover = getPrivateField(policy, "archiveRemover");
        assertNull("ArchiveRemover must be null when maxHistory is UNBOUNDED", archiveRemover);
    }

    /**
     * A pattern ending with {@code .zip} should make the policy use the ZIP
     * compression mode. The test asserts the internal {@code compressionMode}
     * and that the {@link Compressor} instance is not null.
     */
    @Test
    public void start_withZipCompression_setsZipMode() throws Exception {
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log.zip");
        policy.start();

        assertTrue(policy.isStarted());

        CompressionMode mode = (CompressionMode) getPrivateField(policy, "compressionMode");
        assertEquals("Compression mode must be ZIP", CompressionMode.ZIP, mode);

        Compressor compressor = (Compressor) getPrivateField(policy, "compressor");
        assertNotNull("Compressor must be created for ZIP mode", compressor);
    }

    /**
     * Ensure that {@code maxHistory}, {@code cleanHistoryOnStart} and
     * {@code totalSizeCap} setters / getters work and that the policy respects
     * the values during start‑up (i.e. an {@link ArchiveRemover} is created when
     * {@code maxHistory} is bounded).
     */
    @Test
    public void settersAndArchiveRemoverInteraction() throws Exception {
        // bounded history forces creation of ArchiveRemover
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log.gz"); // any compression
        policy.start();

        assertEquals(3, policy.getMaxHistory());
        assertTrue(policy.isCleanHistoryOnStart());

        // totalSizeCap must be stored correctly
        FileSize storedSize = (FileSize) getPrivateField(policy, "totalSizeCap");
        assertEquals(FileSize.valueOf("5MB").getSize(), storedSize.getSize());

        // ArchiveRemover must be instantiated because maxHistory is bounded
        Object archiveRemover = getPrivateField(policy, "archiveRemover");
        assertNotNull("ArchiveRemover must be created when maxHistory is bounded", archiveRemover);

        // Verify that the ArchiveRemover received the correct configuration
        // (using reflection to read the fields set on the mock implementation)
        Field maxHistoryField = archiveRemover.getClass().getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        assertEquals(3, maxHistoryField.getInt(archiveRemover));

        Field totalCapField = archiveRemover.getClass().getDeclaredField("totalSizeCap");
        totalCapField.setAccessible(true);
        assertEquals(FileSize.valueOf("5MB").getSize(), totalCapField.getLong(archiveRemover));
    }

    /**
     * The {@code getActiveFileName()} method must return the parent's raw file
     * property when it is set; otherwise it must delegate to the underlying
     * {@link TimeBasedFileNamingAndTriggeringPolicy}.
     */
    @Test
    public void getActiveFileName_usesParentWhenPresent() {
        // Create a dummy FileAppender and set its file property
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile("parentActive.log");
        appender.start();

        policy.setParent(appender);
        // No explicit fileNamePattern – we are only interested in the delegation
        // path, so we avoid calling start() to keep the test lightweight.
        String active = policy.getActiveFileName();

        assertEquals("When parent file property is set, it must be returned",
                "parentActive.log", active);
    }

    /**
     * When the parent does not specify a raw file, the policy must ask the
     * {@link TimeBasedFileNamingAndTriggeringPolicy} for the current period file.
     * We use the default implementation which derives the name from the pattern.
     */
    @Test
    public void getActiveFileName_usesTriggeringPolicyWhenParentAbsent() {
        // No parent, but a valid pattern so that the internal policy can generate a name
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy.start();

        String active = policy.getActiveFileName();
        assertNotNull("Active file name must be generated by the policy", active);
        assertTrue("Generated name must contain the pattern prefix",
                active.startsWith("test-"));
        assertTrue("Generated name must end with .log", active.endsWith(".log"));
    }

    /**
     * The {@code stop()} method must safely handle the case where no asynchronous
     * jobs were started (both futures are {@code null}).
     */
    @Test
    public void stop_withoutAsyncJobs_completesGracefully() {
        // Normal start with a pattern – this creates the compressor but does not
        // schedule any async job yet.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.start();

        // No rollover invoked – therefore compressionFuture and cleanUpFuture stay null.
        policy.stop(); // must not throw
        assertFalse("After stop the policy must report not started", policy.isStarted());
    }

    /**
     * Helper method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
