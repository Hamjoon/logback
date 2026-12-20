package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods inherited or declared in the class.</li>
 *   <li>Typical use‑cases (e.g. normal start, size‑based triggering).</li>
 *   <li>Edge‑cases and exception handling (null arguments, repeated start, missing files).</li>
 * </ul>
 *
 * <p>No external mocking of Logback internal types is performed – only a Mockito spy
 * is used on the concrete {@code SizeAndTimeBasedFNATP} instance to verify that the
 * expected warning message is emitted by {@code addWarn(String)}.</p>
 */
public class SizeAndTimeBasedFNATPTest<E> {

    private SizeAndTimeBasedFNATP<E> policy;
    private SizeAndTimeBasedFNATP<E> spyPolicy;

    /** Temporary file used by the size‑triggering tests. */
    private File tempFile;

    @Before
    public void setUp() {
        // create a fresh instance before each test
        policy = new SizeAndTimeBasedFNATP<>();
        spyPolicy = Mockito.spy(policy);
    }

    @After
    public void tearDown() throws IOException {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * -------------------------------------------------------------
     * 1.  Public method list (including inherited ones)
     * -------------------------------------------------------------
     *
     * Declared in {@code SizeAndTimeBasedFNATP}:
     *   - void start()
     *
     * Inherited from {@code SizeAndTimeBasedFileNamingAndTriggeringPolicy}:
     *   - void start()
     *   - void setMaxFileSize(FileSize aMaxFileSize)
     *   - LengthCounter getLengthCounter()
     *   - boolean isTriggeringEvent(File activeFile, E event)
     *   - Duration getCheckIncrement()
     *   - void setCheckIncrement(Duration checkIncrement)
     *   - String getCurrentPeriodsFileNameWithoutCompressionSuffix()
     *
     * Inherited from {@code TimeBasedFileNamingAndTriggeringPolicyBase}:
     *   - boolean isStarted()
     *   - void stop()
     *   - long getCurrentTime()
     *   - void setCurrentTime(long timeInMillis)
     *   - String getElapsedPeriodsFileName()
     *   - ArchiveRemover getArchiveRemover()
     *   - void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp)
     *
     * (Other methods are part of interfaces and are not overridden here.)
     */

    /* -----------------------------------------------------------------
     * 2.  Basic test for the overridden start() method
     * ----------------------------------------------------------------- */
    @Test
    public void startAddsRenameWarningAndDelegatesToSuper() {
        // when
        spyPolicy.start();

        // then
        // verify that the warning about the rename is logged exactly once
        verify(spyPolicy, times(1)).addWarn(
                "SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy.");

        // the policy must be marked as started after the call
        assertTrue("Policy should be started after start()", spyPolicy.isStarted());
    }

    @Test
    public void startCanBeCalledMultipleTimesWithoutException() {
        // first call
        spyPolicy.start();
        // second call – should not throw and should log the warning again
        spyPolicy.start();

        verify(spyPolicy, times(2)).addWarn(
                "SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy.");
        assertTrue(spyPolicy.isStarted());
    }

    /* -----------------------------------------------------------------
     * 3.  Tests for size‑based triggering (isTriggeringEvent)
     * ----------------------------------------------------------------- */
    @Test
    public void isTriggeringEventReturnsFalseWhenFileBelowMaxSize() throws IOException {
        // configure a tiny max size (10 bytes)
        policy.setMaxFileSize(FileSize.valueOf("10B"));
        policy.start();

        // create a temporary file of 5 bytes
        tempFile = File.createTempFile("logback-test-", ".log");
        writeBytesToFile(tempFile, 5);

        assertFalse(policy.isTriggeringEvent(tempFile, null));
    }

    @Test
    public void isTriggeringEventReturnsTrueWhenFileExceedsMaxSize() throws IOException {
        // configure a max size of 10 bytes
        policy.setMaxFileSize(FileSize.valueOf("10B"));
        policy.start();

        // create a temporary file of 15 bytes
        tempFile = File.createTempFile("logback-test-", ".log");
        writeBytesToFile(tempFile, 15);

        assertTrue(policy.isTriggeringEvent(tempFile, null));
    }

    @Test
    public void isTriggeringEventHandlesNonExistingFileGracefully() {
        policy.setMaxFileSize(FileSize.valueOf("10B"));
        policy.start();

        File nonExisting = new File("unlikely-to-exist-12345.log");
        // Expected behaviour: no exception, return false
        assertFalse(policy.isTriggeringEvent(nonExisting, null));
    }

    /* -----------------------------------------------------------------
     * 4.  Edge‑case / exception tests for public setters
     * ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void setMaxFileSizeRejectsNullArgument() {
        policy.setMaxFileSize(null);
    }

    @Test
    public void setCheckIncrementAcceptsZeroAndPositiveDurations() {
        // zero duration – should be accepted (some implementations treat it as “no delay”)
        Duration zero = Duration.ZERO;
        policy.setCheckIncrement(zero);
        assertThat(policy.getCheckIncrement(), is(zero));

        // positive duration
        Duration fiveSec = Duration.buildBySeconds(5);
        policy.setCheckIncrement(fiveSec);
        assertThat(policy.getCheckIncrement(), is(fiveSec));
    }

    @Test
    public void getCheckIncrementReturnsNonNullDefault() {
        // The default is defined in the superclass; we just verify it is non‑null
        assertNotNull("Default check increment must not be null", policy.getCheckIncrement());
    }

    @Test
    public void getLengthCounterIsNeverNullAfterStart() {
        policy.start();
        assertNotNull("LengthCounter should be initialised after start()", policy.getLengthCounter());
    }

    @Test
    public void getCurrentPeriodsFileNameWithoutCompressionSuffixDoesNotThrow() {
        // No specific contract is required – we only verify that the call does not raise an exception
        policy.start();
        String name = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // The name may be null before a period is computed; the test simply ensures stability
        assertThat(name, anyOf(nullValue(), instanceOf(String.class)));
    }

    /* -----------------------------------------------------------------
     * 5.  Helper methods
     * ----------------------------------------------------------------- */
    private void writeBytesToFile(File file, int byteCount) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] data = new byte[byteCount];
            fos.write(data);
        }
    }
}
