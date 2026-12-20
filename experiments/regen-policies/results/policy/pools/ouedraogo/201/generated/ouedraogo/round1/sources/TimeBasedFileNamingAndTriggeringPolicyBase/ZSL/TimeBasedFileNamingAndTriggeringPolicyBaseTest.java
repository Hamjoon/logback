package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.FileNamePattern;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal start-up path (date token present, collision‑free pattern)</li>
 *   <li>failure when the file name pattern does not contain a date token</li>
 *   <li>behaviour of {@code computeNextCheck}</li>
 *   <li>accessors for current time, elapsed periods file name, and current period file name</li>
 *   <li>error handling helpers (withErrors / isErrorFree)</li>
 *   <li>stop behaviour</li>
 * </ul>
 *
 * A minimal concrete subclass {@code TestPolicy} is used to instantiate the abstract base class.
 * Real {@link TimeBasedRollingPolicy} objects are used, but their internal {@code FileNamePattern}
 * fields are replaced with Mockito mocks via reflection – this avoids having to rely on the full
 * Logback configuration machinery while still exercising the real logic of the base class.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class. No additional behaviour is needed.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        // No extra implementation – we only need a concrete class to instantiate.
    }

    private TestPolicy policy;
    private TimeBasedRollingPolicy<Object> tbrp;
    private DateTokenConverter<Object> dtcMock;
    private FileNamePattern fileNamePatternMock;
    private FileNamePattern fileNamePatternWithoutCompSuffixMock;

    @Before
    public void setUp() throws Exception {
        // -----------------------------------------------------------------
        // Create a real TimeBasedRollingPolicy instance (the class is concrete)
        // -----------------------------------------------------------------
        tbrp = new TimeBasedRollingPolicy<>();

        // -----------------------------------------------------------------
        // Mock the DateTokenConverter that will be returned from the pattern
        // -----------------------------------------------------------------
        dtcMock = mock(DateTokenConverter.class);
        when(dtcMock.getZoneId()).thenReturn(null);                 // no explicit zone
        when(dtcMock.getDatePattern()).thenReturn("yyyy-MM-dd");   // a simple daily pattern

        // -----------------------------------------------------------------
        // Mock FileNamePattern – only the methods used by the base class are needed
        // -----------------------------------------------------------------
        fileNamePatternMock = mock(FileNamePattern.class);
        when(fileNamePatternMock.getPrimaryDateTokenConverter()).thenReturn(dtcMock);
        when(fileNamePatternMock.getPattern()).thenReturn("test-%d{yyyy-MM-dd}.log");

        fileNamePatternWithoutCompSuffixMock = mock(FileNamePattern.class);
        // The conversion will be stubbed per‑test where needed.

        // -----------------------------------------------------------------
        // Inject the mocked patterns into the TimeBasedRollingPolicy instance.
        // The fields are package‑private in the real Logback class, therefore we
        // set them via reflection.
        // -----------------------------------------------------------------
        setField(tbrp, "fileNamePattern", fileNamePatternMock);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", fileNamePatternWithoutCompSuffixMock);

        // -----------------------------------------------------------------
        // Create the policy under test and wire the rolling policy.
        // -----------------------------------------------------------------
        policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    /**
     * Utility method to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility method to read a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    // -----------------------------------------------------------------
    // 1. Normal start‑up path
    // -----------------------------------------------------------------
    @Test
    public void testStartHappyPath() throws Exception {
        // Force a deterministic current time
        long forcedNow = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        policy.setCurrentTime(forcedNow);

        // Start the policy – this should initialise rc, dateInCurrentPeriod and atomicNextCheck
        policy.start();

        // Verify that the policy is still marked as error‑free
        assertTrue("Policy should be error‑free after successful start", policy.isErrorFree());

        // Verify that the internal dateInCurrentPeriod matches the forced time
        Instant stored = (Instant) getField(policy, "dateInCurrentPeriod");
        assertEquals("dateInCurrentPeriod should be set to the forced current time",
                Instant.ofEpochMilli(forcedNow), stored);

        // Verify that the next check instant is after the current one (i.e. next day for the pattern)
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        long nextCheck = atomicNextCheck.get();
        assertThat("Next check must be > current time", nextCheck, greaterThan(forcedNow));

        // The RollingCalendar that was created should be collision‑free for the daily pattern
        RollingCalendar rc = (RollingCalendar) getField(policy, "rc");
        assertTrue("RollingCalendar should report collision‑free for daily pattern", rc.isCollisionFree());
    }

    // -----------------------------------------------------------------
    // 2. Start fails when the file name pattern does not contain a DateToken
    // -----------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenNoDateToken() throws Exception {
        // Make the primary date token converter return null
        when(fileNamePatternMock.getPrimaryDateTokenConverter()).thenReturn(null);

        // Attempt to start – should throw IllegalStateException
        policy.start();
    }

    // -----------------------------------------------------------------
    // 3. computeNextCheck delegates correctly to RollingCalendar
    // -----------------------------------------------------------------
    @Test
    public void testComputeNextCheckUsesRollingCalendar() throws Exception {
        // Create a custom RollingCalendar that returns a fixed instant for the next trigger
        RollingCalendar customRc = new RollingCalendar("yyyy-MM-dd") {
            @Override
            public Instant getNextTriggeringDate(Instant instant) {
                // Always add exactly 24 hours
                return instant.plusSeconds(24 * 60 * 60);
            }
        };
        // Inject the custom calendar
        setField(policy, "rc", customRc);

        long base = 1_600_000_000_000L; // arbitrary base timestamp
        long next = policy.computeNextCheck(base);
        assertEquals("Next check should be exactly 24 h later",
                base + 24L * 60 * 60 * 1000, next);
    }

    // -----------------------------------------------------------------
    // 4. getCurrentPeriodsFileNameWithoutCompressionSuffix delegates to the pattern
    // -----------------------------------------------------------------
    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // Prepare a known Instant
        Instant knownInstant = Instant.parse("2023-01-01T00:00:00Z");
        setField(policy, "dateInCurrentPeriod", knownInstant);

        // Stub the conversion
        when(fileNamePatternWithoutCompSuffixMock.convert(knownInstant)).thenReturn("log-2023-01-01.txt");

        String result = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("log-2023-01-01.txt", result);
    }

    // -----------------------------------------------------------------
    // 5. getCurrentTime / setCurrentTime
    // -----------------------------------------------------------------
    @Test
    public void testCurrentTimeManipulation() {
        // By default, artificialCurrentTime is -1 → should return System.currentTimeMillis()
        long systemNow = System.currentTimeMillis();
        long policyNow = policy.getCurrentTime();
        assertTrue("Policy should return a value close to System.currentTimeMillis()", Math.abs(policyNow - systemNow) < 2000);

        // Force a specific time
        long forced = 123456789L;
        policy.setCurrentTime(forced);
        assertEquals(forced, policy.getCurrentTime());
    }

    // -----------------------------------------------------------------
    // 6. withErrors / isErrorFree
    // -----------------------------------------------------------------
    @Test
    public void testErrorHandlingFlags() throws Exception {
        // Initially errorFree should be true
        assertTrue(policy.isErrorFree());

        // Invoke the protected withErrors() via reflection
        policy.withErrors();
        assertFalse("After withErrors() the policy must report !errorFree", policy.isErrorFree());
    }

    // -----------------------------------------------------------------
    // 7. stop() clears the started flag
    // -----------------------------------------------------------------
    @Test
    public void testStopClearsStartedFlag() throws Exception {
        // Manually set started = true (the start() method does not change it)
        setField(policy, "started", true);
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse("After stop() the policy must report !started", policy.isStarted());
    }

    // -----------------------------------------------------------------
    // 8. getElapsedPeriodsFileName – default is null (no extra logic)
    // -----------------------------------------------------------------
    @Test
    public void testGetElapsedPeriodsFileName() {
        assertNull("elapsedPeriodsFileName is null by default", policy.getElapsedPeriodsFileName());
    }
}
