package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_isTriggeringEvent_Test {

    private SizeAndTimeBasedFNATP<Object> policy;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh policy instance for each test
        policy = new SizeAndTimeBasedFNATP<>();
        // The policy needs to be started before it can be used.
        // In a real environment the associated RollingPolicy would be set,
        // but for the purpose of these unit tests the default start() is sufficient.
        policy.start();
        // Create a temporary file that will act as the active log file.
        tempFile = Files.createTempFile("logback-test-", ".log").toFile();
        // Ensure the file is empty initially.
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.flush();
        }
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Delete the temporary file if it still exists.
        if (tempFile != null && tempFile.exists()) {
            assertTrue(tempFile.delete(), "Failed to delete temporary log file");
        }
    }

    /**
     * Helper to set the {@code atomicNextCheck} field via reflection.
     */
    private static void setAtomicNextCheck(SizeAndTimeBasedFNATP<?> policy, long value) throws Exception {
        // The field is declared in the superclass {@code TimeBasedFileNamingAndTriggeringPolicyBase}
        Field atomicNextCheckField = policy.getClass().getSuperclass().getDeclaredField("atomicNextCheck");
        atomicNextCheckField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomic = (java.util.concurrent.atomic.AtomicLong) atomicNextCheckField.get(policy);
        atomic.set(value);
    }

    private static AtomicLong getAtomicNextCheck(SizeAndTimeBasedFNATP<?> p) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("atomicNextCheck");
        f.setAccessible(true);
        return (AtomicLong) f.get(p);
    }

    private static Instant getDateInCurrentPeriod(SizeAndTimeBasedFNATP<?> p) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("dateInCurrentPeriod");
        f.setAccessible(true);
        return (Instant) f.get(p);
    }

    private static void setDateInCurrentPeriod(SizeAndTimeBasedFNATP<?> p, Instant instant) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("dateInCurrentPeriod");
        f.setAccessible(true);
        f.set(p, instant);
    }

    private static String getElapsedPeriodsFileName(SizeAndTimeBasedFNATP<?> p) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("elapsedPeriodsFileName");
        f.setAccessible(true);
        return (String) f.get(p);
    }

    private static void setElapsedPeriodsFileName(SizeAndTimeBasedFNATP<?> p, String value) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("elapsedPeriodsFileName");
        f.setAccessible(true);
        f.set(p, value);
    }

    private static int getCurrentPeriodsCounter(SizeAndTimeBasedFNATP<?> p) throws Exception {
        Field f = p.getClass().getDeclaredField("currentPeriodsCounter");
        f.setAccessible(true);
        return f.getInt(p);
    }

    private static void setCurrentPeriodsCounter(SizeAndTimeBasedFNATP<?> p, int value) throws Exception {
        Field f = p.getClass().getDeclaredField("currentPeriodsCounter");
        f.setAccessible(true);
        f.setInt(p, value);
    }

    private static TimeBasedRollingPolicy<?> getTbrp(SizeAndTimeBasedFNATP<?> p) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("tbrp");
        f.setAccessible(true);
        return (TimeBasedRollingPolicy<?>) f.get(p);
    }

    private static void setTbrp(SizeAndTimeBasedFNATP<?> p, TimeBasedRollingPolicy<?> tbrp) throws Exception {
        Field f = p.getClass().getSuperclass().getDeclaredField("tbrp");
        f.setAccessible(true);
        f.set(p, tbrp);
    }

    /**
     * Verify that when the active file size exceeds the configured maximum,
     * {@code isTriggeringEvent} returns {@code true}.
     */
    @Test
    void sizeBasedTriggerWhenFileExceedsMaxSize() throws Exception {
        // Write 2 KB of data to the temporary file.
        byte[] data = new byte[2 * 1024];
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }
        // Configure the policy to trigger at 1 KB.
        policy.setMaxFileSize(new FileSize(1024L));
        // Prevent the time‑based branch from being taken by setting the next
        // check far in the future.
        setAtomicNextCheck(policy, Long.MAX_VALUE);
        // The event object is not used by the implementation, so we can pass null.
        boolean triggered = policy.isTriggeringEvent(tempFile, null);
        assertTrue(triggered, "Expected size‑based triggering because file size > maxFileSize");
    }

    /**
     * Verify that when the current time is past the next scheduled check,
     * {@code isTriggeringEvent} returns {@code true} (time‑based trigger).
     */
    @Test
    void timeBasedTriggerWhenCurrentTimeExceedsNextCheck() throws Exception {
        // Ensure the file is smaller than any reasonable max size so the size path
        // would not fire.
        // 10 MiB
        policy.setMaxFileSize(new FileSize(10 * 1024L * 1024L));
        // Force the next check to be a time in the past (e.g., epoch start).
        setAtomicNextCheck(policy, 0L);
        // The policy uses the system clock via getCurrentTime().  By default it
        // returns System.currentTimeMillis(), which is certainly > 0, so the
        // time‑based branch will be taken.
        boolean triggered = policy.isTriggeringEvent(tempFile, null);
        assertTrue(triggered, "Expected time‑based triggering because currentTime >= nextCheck");
    }

    /**
     * Verify that when neither the time nor the size conditions are met,
     * {@code isTriggeringEvent} returns {@code false}.
     */
    @Test
    void noTriggerWhenBelowSizeAndBeforeNextCheck() throws Exception {
        // Write 512 bytes to the temporary file.
        byte[] data = new byte[512];
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }
        // Set a max size larger than the file.
        // 1 KB
        policy.setMaxFileSize(new FileSize(1024L));
        // Set the next check far in the future.
        setAtomicNextCheck(policy, Long.MAX_VALUE);
        boolean triggered = policy.isTriggeringEvent(tempFile, null);
        assertFalse(triggered, "Expected no triggering because size < maxFileSize and time check not reached");
    }

    @Test
    void timeBasedTriggerUpdatesStateAndResetsCounters() throws Exception {
        // ---- arrange -------------------------------------------------------
        // make the time‑based branch fire
        setAtomicNextCheck(policy, 0L);
        // set a known date and a non‑zero counter to verify they are changed
        Instant originalInstant = Instant.ofEpochMilli(1_000L);
        setDateInCurrentPeriod(policy, originalInstant);
        setCurrentPeriodsCounter(policy, 7);
        // mock the rolling policy and its filename pattern
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockTbrp.fileNamePatternWithoutCompSuffix).thenReturn(mockPattern);
        when(mockPattern.convertMultipleArguments(any(Instant.class), anyInt())).thenReturn("generatedFileName");
        setTbrp(policy, mockTbrp);
        // ---- act -----------------------------------------------------------
        boolean triggered = policy.isTriggeringEvent(tempFile, null);
        // ---- assert --------------------------------------------------------
        assertTrue(triggered, "Time‑based trigger should return true");
        // atomicNextCheck must have been moved forward (greater than now)
        long nextCheck = getAtomicNextCheck(policy).get();
        assertTrue(nextCheck > System.currentTimeMillis(), "atomicNextCheck should be updated to a future timestamp");
        // elapsedPeriodsFileName must contain the value returned by the mock pattern
        assertEquals("generatedFileName", getElapsedPeriodsFileName(policy), "elapsedPeriodsFileName should be set by the pattern conversion");
        // counter reset to 0
        assertEquals(0, getCurrentPeriodsCounter(policy), "currentPeriodsCounter must be reset to 0 after time‑based rollover");
        // dateInCurrentPeriod must have been refreshed (later than original)
        Instant newInstant = getDateInCurrentPeriod(policy);
        assertTrue(newInstant.toEpochMilli() > originalInstant.toEpochMilli(), "dateInCurrentPeriod should be updated to the current time");
    }

    @Test
    void timeBasedTriggerWhenCurrentTimeEqualsNextCheck() throws Exception {
        // ---- arrange -------------------------------------------------------
        // Use a spy to control the current time returned by getCurrentTime()
        SizeAndTimeBasedFNATP<Object> spyPolicy = spy(policy);
        long fixedTime = System.currentTimeMillis();
        doReturn(fixedTime).when(spyPolicy).getCurrentTime();
        // set atomicNextCheck to the exact same value
        setAtomicNextCheck(spyPolicy, fixedTime);
        // mock the rolling policy to avoid NPE
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockTbrp.fileNamePatternWithoutCompSuffix).thenReturn(mockPattern);
        when(mockPattern.convertMultipleArguments(any(Instant.class), anyInt())).thenReturn("boundaryFile");
        setTbrp(spyPolicy, mockTbrp);
        // ---- act -----------------------------------------------------------
        boolean triggered = spyPolicy.isTriggeringEvent(tempFile, null);
        // ---- assert --------------------------------------------------------
        assertTrue(triggered, "When currentTime == nextCheck the method must treat it as a time‑based trigger");
        assertEquals("boundaryFile", getElapsedPeriodsFileName(spyPolicy), "elapsedPeriodsFileName should be set even on the boundary case");
    }

    @Test
    void sizeBasedTriggerWhenMaxFileSizeUnset() throws Exception {
        // write 20 KB to the file
        byte[] data = new byte[20 * 1024];
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }
        // do NOT set maxFileSize (remains null)
        setAtomicNextCheck(policy, Long.MAX_VALUE);
        assertFalse(policy.isTriggeringEvent(tempFile, null), "When maxFileSize is null the size‑based trigger must be ignored");
    }

    @Test
    void nullActiveFileHandledGracefully() throws Exception {
        setAtomicNextCheck(policy, Long.MAX_VALUE);
        assertFalse(policy.isTriggeringEvent(null, null), "Passing a null activeFile should result in false without throwing");
    }

    @Test
    void nonExistentFileDoesNotTrigger() throws Exception {
        File nonExistent = new File("/tmp/this-file-should-not-exist-12345.log");
        assertFalse(nonExistent.exists(), "Pre‑condition: file must not exist");
        setAtomicNextCheck(policy, Long.MAX_VALUE);
        assertFalse(policy.isTriggeringEvent(nonExistent, null), "Non‑existent file should be treated as size 0 and not trigger");
    }

    @Test
    void sizeBasedTriggerWithNonNullEvent() throws Exception {
        // write 20 KB to the file
        byte[] data = new byte[20 * 1024];
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }
        // 10 KB
        policy.setMaxFileSize(new FileSize(10 * 1024L));
        setAtomicNextCheck(policy, Long.MAX_VALUE);
        assertTrue(policy.isTriggeringEvent(tempFile, new Object()), "Non‑null event should not affect size‑based evaluation");
    }

    @Test
    void timeBasedTriggerThrowsNPEWhenTbrpIsNull() throws Exception {
        // Ensure tbrp is null (default after start())
        assertNull(getTbrp(policy), "Pre‑condition: tbrp must be null for this test");
        // Force time‑based path
        setAtomicNextCheck(policy, 0L);
        // No need to set other fields – the NPE will be thrown before they are used
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(tempFile, null), "When tbrp is null the method should propagate the NullPointerException");
    }
}
