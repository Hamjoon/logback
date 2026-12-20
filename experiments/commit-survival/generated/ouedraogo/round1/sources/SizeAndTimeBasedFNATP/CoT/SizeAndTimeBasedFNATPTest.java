/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP}.
 *
 * <p>Public methods of {@code SizeAndTimeBasedFNATP} (including inherited ones that are
 * overridden) are:</p>
 *
 * <ul>
 *   <li> {@code public SizeAndTimeBasedFNATP()}</li>
 *   <li> {@code public SizeAndTimeBasedFNATP(Usage usage)}</li>
 *   <li> {@code public void start()}</li>
 *   <li> {@code public boolean isTriggeringEvent(File activeFile, E event)}</li>
 *   <li> {@code public Duration getCheckIncrement()}</li>
 *   <li> {@code public void setCheckIncrement(Duration checkIncrement)}</li>
 *   <li> {@code public String getCurrentPeriodsFileNameWithoutCompressionSuffix()}</li>
 *   <li> {@code public void setMaxFileSize(FileSize aMaxFileSize)}</li>
 * </ul>
 *
 * <p>The tests below cover the basic behaviour of each public method, as well as
 * edge‑cases such as null arguments, size‑based triggering, time‑based triggering and
 * the interaction with {@link SimpleInvocationGate} when a {@code checkIncrement}
 * is supplied.</p>
 */
package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import org.mockito.Mockito;

/**
 * Test class for {@link SizeAndTimeBasedFNATP}.
 */
public class SizeAndTimeBasedFNATPTest {

    private SizeAndTimeBasedFNATP<Object> fnap;
    private TimeBasedRollingPolicy<Object> mockTbrp;
    private FileNamePattern mockPatternWithoutComp;
    private FileNamePattern mockPattern;

    /**
     * Helper to set a private or package‑private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field " + fieldName + " not found in hierarchy of " + target.getClass());
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to read a private field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field " + fieldName + " not found in hierarchy of " + target.getClass());
        }
        f.setAccessible(true);
        return f.get(target);
    }

    @Before
    public void setUp() throws Exception {
        // Create the FNATP instance with the default usage (DIRECT)
        fnap = new SizeAndTimeBasedFNATP<>();

        // Mock the TimeBasedRollingPolicy and its FileNamePattern fields
        mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        mockPatternWithoutComp = Mockito.mock(FileNamePattern.class);
        mockPattern = Mockito.mock(FileNamePattern.class);

        // Stub the conversion to return a deterministic file name
        Mockito.when(mockPatternWithoutComp.convertMultipleArguments(Mockito.any(Instant.class), Mockito.anyInt()))
               .thenReturn("logfile.log");

        // Set the mocked patterns onto the mocked rolling policy
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockPatternWithoutComp);
        setField(mockTbrp, "fileNamePattern", mockPattern);
        setField(mockTbrp, "fileNamePatternStr", "%d{yyyy-MM-dd}.%i.log"); // a pattern containing both %d and %i

        // Wire the mocked rolling policy into the FNATP instance
        setField(fnap, "tbrp", mockTbrp);

        // Initialise dateInCurrentPeriod to a known instant (e.g. epoch)
        fnap.setCurrentTime(0L);
        // The superclass stores the date in a protected field; we set it directly
        setField(fnap, "dateInCurrentPeriod", Instant.EPOCH);
        // Initialise the atomic next‑check to a far future value so that time‑based
        // triggering does not happen unless we explicitly change it.
        setField(fnap, "atomicNextCheck", new AtomicLong(Long.MAX_VALUE));
    }

    @After
    public void tearDown() {
        // Clean up any temporary files created in tests
        // (handled by each test individually)
    }

    // -------------------------------------------------------------------------
    // Basic getter / setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetCheckIncrement() {
        Duration inc = Duration.buildBySeconds(10);
        fnap.setCheckIncrement(inc);
        assertEquals(inc, fnap.getCheckIncrement());
    }

    @Test
    public void testSetMaxFileSize() {
        FileSize size = FileSize.valueOf("2KB");
        fnap.setMaxFileSize(size);
        // Verify via reflection that the field was set correctly
        try {
            FileSize stored = (FileSize) getField(fnap, "maxFileSize");
            assertEquals(size.getSize(), stored.getSize());
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // isTriggeringEvent – edge cases
    // -------------------------------------------------------------------------

    @Test
    public void testIsTriggeringEvent_NullActiveFile() {
        // maxFileSize must be set otherwise the method will early‑exit with a warning
        fnap.setMaxFileSize(FileSize.valueOf("1KB"));
        boolean result = fnap.isTriggeringEvent(null, new Object());
        assertFalse("Triggering should be false when activeFile is null", result);
    }

    @Test
    public void testIsTriggeringEvent_NullMaxFileSize() {
        // Create a temporary file (size does not matter)
        File temp = null;
        try {
            temp = File.createTempFile("logback-test", ".log");
            boolean result = fnap.isTriggeringEvent(temp, new Object());
            assertFalse("Triggering should be false when maxFileSize is null", result);
        } catch (IOException e) {
            fail("Failed to create temporary file: " + e.getMessage());
        } finally {
            if (temp != null) temp.delete();
        }
    }

    // -------------------------------------------------------------------------
    // isTriggeringEvent – size based triggering
    // -------------------------------------------------------------------------

    @Test
    public void testIsTriggeringEvent_SizeBasedTriggerTrue() throws Exception {
        // Set a very small max size (1 byte) so that any non‑empty file triggers
        fnap.setMaxFileSize(FileSize.valueOf("1B"));

        // Create a temporary file with 2 bytes
        File temp = File.createTempFile("logback-size-trigger", ".log");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            fos.write(new byte[] {0x01, 0x02});
        }

        // Ensure the invocation gate will allow the check (no checkIncrement set)
        boolean result = fnap.isTriggeringEvent(temp, new Object());
        assertTrue("Triggering should be true when file size >= maxFileSize", result);

        // Verify that the internal counter was incremented (it starts at 0)
        int counter = (int) getField(fnap, "currentPeriodsCounter");
        assertEquals(1, counter);
    }

    @Test
    public void testIsTriggeringEvent_SizeBasedTriggerFalseBelowThreshold() throws Exception {
        // Set max size to 10KB
        fnap.setMaxFileSize(FileSize.valueOf("10KB"));

        // Create a temporary file of 1KB
        File temp = File.createTempFile("logback-size-no-trigger", ".log");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            byte[] data = new byte[1024]; // 1KB
            fos.write(data);
        }

        boolean result = fnap.isTriggeringEvent(temp, new Object());
        assertFalse("Triggering should be false when file size < maxFileSize", result);

        // Counter must stay at its initial value (0)
        int counter = (int) getField(fnap, "currentPeriodsCounter");
        assertEquals(0, counter);
    }

    // -------------------------------------------------------------------------
    // isTriggeringEvent – checkIncrement (InvocationGate) handling
    // -------------------------------------------------------------------------

    @Test
    public void testIsTriggeringEvent_WithCheckIncrement_GatesTooSoon() throws Exception {
        // Set a max size that would normally trigger
        fnap.setMaxFileSize(FileSize.valueOf("1B"));
        // Set a check increment of 1 hour – the gate will consider the first call “too soon”
        Duration oneHour = Duration.buildByHours(1);
        fnap.setCheckIncrement(oneHour);

        // The start() method creates the proper SimpleInvocationGate; we invoke it manually
        fnap.start();

        // Create a tiny temporary file
        File temp = File.createTempFile("logback-gate", ".log");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            fos.write(new byte[] {0x01});
        }

        // First call – should be blocked by the gate
        boolean first = fnap.isTriggeringEvent(temp, new Object());
        assertFalse("First call should be blocked by SimpleInvocationGate", first);

        // Simulate passage of time beyond the increment
        long later = System.currentTimeMillis() + oneHour.getMilliseconds() + 1;
        setField(fnap, "dateInCurrentPeriod", Instant.ofEpochMilli(later));
        // Also set atomicNextCheck far in the future so time‑based path is not taken
        setField(fnap, "atomicNextCheck", new AtomicLong(Long.MAX_VALUE));

        // Second call – now the gate allows the check, size trigger should fire
        boolean second = fnap.isTriggeringEvent(temp, new Object());
        assertTrue("Second call should pass the gate and trigger based on size", second);
    }

    // -------------------------------------------------------------------------
    // isTriggeringEvent – time based triggering
    // -------------------------------------------------------------------------

    @Test
    public void testIsTriggeringEvent_TimeBasedTriggerTrue() throws Exception {
        // Force the atomicNextCheck to be in the past so the time‑based branch is taken
        setField(fnap, "atomicNextCheck", new AtomicLong(0L));

        // Provide a dummy active file (size does not matter because time path wins)
        File dummy = File.createTempFile("logback-time-trigger", ".log");

        // Ensure maxFileSize is set to avoid early‑exit warnings
        fnap.setMaxFileSize(FileSize.valueOf("1KB"));

        // Call isTriggeringEvent – should return true because currentTime >= nextCheck
        boolean result = fnap.isTriggeringEvent(dummy, new Object());
        assertTrue("Triggering should be true when time based roll‑over condition is met", result);

        // Verify that the elapsedPeriodsFileName was set via the mocked pattern
        String elapsed = fnap.getElapsedPeriodsFileName();
        assertEquals("logfile.log", elapsed);
    }

    // -------------------------------------------------------------------------
    // getCurrentPeriodsFileNameWithoutCompressionSuffix – basic functionality
    // -------------------------------------------------------------------------

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // The mock pattern returns a constant name regardless of arguments
        String name = fnap.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("logfile.log", name);
    }

    // -------------------------------------------------------------------------
    // start() – validation of missing tokens (edge case)
    // -------------------------------------------------------------------------

    @Test
    public void testStart_MissingIntegerToken_ResultsInErrorState() throws Exception {
        // Create a fresh FNATP instance
        SizeAndTimeBasedFNATP<Object> fnap2 = new SizeAndTimeBasedFNATP<>();

        // Mock a rolling policy with a pattern that lacks %i
        TimeBasedRollingPolicy<Object> mockPolicy = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPat = Mockito.mock(FileNamePattern.class);
        // Return null for integer token converter to simulate missing %i
        Mockito.when(mockPat.getIntegerTokenConverter()).thenReturn(null);
        // Still provide a valid date token converter
        Mockito.when(mockPat.getPrimaryDateTokenConverter()).thenReturn(new Object());

        setField(mockPolicy, "fileNamePattern", mockPat);
        setField(mockPolicy, "fileNamePatternStr", "%d{yyyy-MM-dd}.log"); // no %i

        setField(fnap2, "tbrp", mockPolicy);
        fnap2.setMaxFileSize(FileSize.valueOf("1KB"));

        // start() should detect the missing integer token and mark the policy as error‑free = false
        fnap2.start();

        boolean errorFree = (boolean) getField(fnap2, "errorFree");
        assertFalse("Policy should not be error‑free when integer token is missing", errorFree);
    }

    // -------------------------------------------------------------------------
    // computeCurrentPeriodsHighestCounterValue – behaviour when no matching files
    // -------------------------------------------------------------------------

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_NoMatchingFiles() throws Exception {
        // Create a temporary directory that is empty
        File emptyDir = new File(System.getProperty("java.io.tmpdir"), "logback-empty-" + System.nanoTime());
        assertTrue(emptyDir.mkdir());

        // Stub the FileFilterUtil to return an empty array for the given stem regex
        // (We cannot change static methods, so we rely on the real implementation which
        // will indeed return an empty array for a non‑existent directory.)

        // Invoke the protected method via reflection
        fnap.computeCurrentPeriodsHighestCounterValue("nonexistentStem");

        int counter = (int) getField(fnap, "currentPeriodsCounter");
        assertEquals("Counter should be 0 when no matching files are found", 0, counter);

        // Cleanup
        emptyDir.delete();
    }
}
