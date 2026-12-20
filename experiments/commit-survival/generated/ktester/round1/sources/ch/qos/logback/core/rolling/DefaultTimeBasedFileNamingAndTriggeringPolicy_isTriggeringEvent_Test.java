package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.junit.jupiter.MockitoExtension;
/**
 * Minimal stub for the pattern object used by {@link TimeBasedRollingPolicy}.
 * The real class resides inside Logback and provides a {@code convert(Instant)} method.
 * Here we only need the method signature for Mockito to create a mock.
 */
// import ch.qos.logback.core.rolling.helper.FileNamePattern;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_Test {

    /**
     * The policy under test – we use a spy so we can stub protected methods.
     */
    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policySpy;

    /**
     * Mock of the rolling policy that provides the file‑name pattern.
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    /**
     * Mock of the pattern object used inside the rolling policy.
     */
    @Mock
    private FileNamePattern mockFileNamePattern;

    /**
     * Minimal stub for the pattern object used by {@link TimeBasedRollingPolicy}.
     * The real class resides inside Logback and provides a {@code convert(Instant)} method.
     * Here we only need the method signature for Mockito to create a mock.
     */
    interface FileNamePattern {

        String convert(Instant instant);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a real instance and then spy it so we can stub protected helpers.
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> realPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policySpy = Mockito.spy(realPolicy);
        // Inject the mocked TimeBasedRollingPolicy into the policy (field name is "tbrp").
        setField(policySpy, "tbrp", mockTbrp);
        // Inject the mocked FileNamePattern into the rolling policy (field name is "fileNamePatternWithoutCompSuffix").
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockFileNamePattern);
        // The convert method should return a deterministic string.
        when(mockFileNamePattern.convert(any(Instant.class))).thenReturn("rolledFileName.log");
        // Initialise the atomicNextCheck field to a known value (will be overwritten per test).
        setField(policySpy, "atomicNextCheck", new AtomicLong(0L));
        // Ensure the dateInCurrentPeriod field is null before each test.
        setField(policySpy, "dateInCurrentPeriod", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing special to clean up; Mockito will reset mocks automatically.
        policySpy = null;
    }

    // -----------------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = getDeclaredField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = getDeclaredField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field getDeclaredField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    /**
     * When the current time is greater than or equal to the stored next‑check time,
     * the policy should trigger a rollover.
     */
    @Test
    void whenCurrentTimeExceedsNextCheck_thenTriggeringEventReturnsTrue() throws Exception {
        // Arrange ------------------------------------------------------------
        long currentTime = 2_000L;
        long nextCheck = 1_000L;
        long newNextCheck = 3_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        // Stub protected helpers.
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        // Act ----------------------------------------------------------------
        boolean result = policySpy.isTriggeringEvent(new File("dummy.log"), new Object());
        // Assert -------------------------------------------------------------
        assertTrue(result, "Expected isTriggeringEvent to return true when time has elapsed");
        assertEquals(newNextCheck, atomicNextCheck.get(), "atomicNextCheck should be updated to the value returned by computeNextCheck");
        String elapsedFileName = (String) getField(policySpy, "elapsedPeriodsFileName");
        assertEquals("rolledFileName.log", elapsedFileName, "elapsedPeriodsFileName should be set to the value returned by the pattern conversion");
        Instant dateInCurrentPeriod = (Instant) getField(policySpy, "dateInCurrentPeriod");
        assertNotNull(dateInCurrentPeriod, "dateInCurrentPeriod should be set after a triggering event");
        assertEquals(Instant.ofEpochMilli(currentTime), dateInCurrentPeriod, "dateInCurrentPeriod should reflect the current time used for the check");
    }

    /**
     * When the current time is smaller than the stored next‑check time,
     * the policy must not trigger a rollover.
     */
    @Test
    void whenCurrentTimeBeforeNextCheck_thenTriggeringEventReturnsFalse() throws Exception {
        // Arrange ------------------------------------------------------------
        long currentTime = 1_500L;
        long nextCheck = 2_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        // Act ----------------------------------------------------------------
        boolean result = policySpy.isTriggeringEvent(new File("dummy.log"), new Object());
        // Assert -------------------------------------------------------------
        assertFalse(result, "Expected isTriggeringEvent to return false when time has not elapsed");
        assertEquals(nextCheck, atomicNextCheck.get(), "atomicNextCheck should stay unchanged when no triggering occurs");
        String elapsedFileName = (String) getField(policySpy, "elapsedPeriodsFileName");
        assertNull(elapsedFileName, "elapsedPeriodsFileName should remain null when no triggering occurs");
    }

    // -----------------------------------------------------------------------
    @Test
    void afterFirstTriggerSecondCallWithSameTimeReturnsFalse() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long initialNextCheck = 1_599_999_000_000L;
        long advancedNextCheck = 1_600_003_600_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(initialNextCheck);
        // First call – should trigger.
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(advancedNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean firstResult = policySpy.isTriggeringEvent(new File("/tmp/log.txt"), null);
        assertTrue(firstResult, "First call must trigger");
        // Second call – same currentTime, but atomicNextCheck now points to a future value.
        doReturn(currentTime).when(policySpy).getCurrentTime();
        boolean secondResult = policySpy.isTriggeringEvent(new File("/tmp/log.txt"), null);
        assertFalse(secondResult, "Second call with same time must not trigger");
        assertEquals(advancedNextCheck, atomicNextCheck.get(), "atomicNextCheck must stay at the advanced value after second call");
    }

    // -----------------------------------------------------------------------
    @Test
    void nullActiveFileStillTriggersWhenTimeConditionMet() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_599_999_000_000L;
        long newNextCheck = 1_600_001_000_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(null, new Object());
        assertTrue(result, "Null activeFile should not prevent triggering");
        assertEquals(newNextCheck, atomicNextCheck.get(), "atomicNextCheck must be updated");
    }

    // -----------------------------------------------------------------------
    @Test
    void nullEventParameterStillTriggersWhenTimeConditionMet() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_600_000_000_000L;
        long newNextCheck = 1_600_002_000_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("/var/log/app.log"), null);
        assertTrue(result, "Null event should not prevent triggering");
        assertEquals(newNextCheck, atomicNextCheck.get(), "atomicNextCheck must be updated");
    }

    // -----------------------------------------------------------------------
    @Test
    void longMaxValueTimestampTriggersWithoutException() throws Exception {
        long currentTime = Long.MAX_VALUE;
        long nextCheck = Long.MAX_VALUE - 1;
        long newNextCheck = Long.MAX_VALUE;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        assertDoesNotThrow(() -> {
            boolean result = policySpy.isTriggeringEvent(new File("/tmp/overflow.log"), null);
            assertTrue(result, "Method should return true for Long.MAX_VALUE timestamp");
        }, "Method must handle Long.MAX_VALUE without throwing");
    }

    // -----------------------------------------------------------------------
    @Test
    void negativeTimestampTriggersCorrectly() throws Exception {
        long currentTime = -1_000_000L;
        long nextCheck = -1_500_000L;
        long newNextCheck = -500_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("/tmp/early.log"), null);
        assertTrue(result, "Negative timestamps should still trigger when condition satisfied");
        assertEquals(newNextCheck, atomicNextCheck.get(), "atomicNextCheck must be updated with the new value");
    }

    // -----------------------------------------------------------------------
    @Test
    void elapsedPeriodsFileNameIsDerivedFromStoredInstant() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_599_999_000_000L;
        long newNextCheck = 1_600_001_000_000L;
        Instant storedInstant = Instant.parse("2023-01-01T00:00:00Z");
        // Set up internal state.
        setField(policySpy, "dateInCurrentPeriod", storedInstant);
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        // Mock pattern conversion for the specific instant.
        when(mockFileNamePattern.convert(storedInstant)).thenReturn("app-2023-01-01.log");
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("/tmp/pattern.log"), null);
        assertTrue(result, "Triggering should occur");
        assertEquals("app-2023-01-01.log", getField(policySpy, "elapsedPeriodsFileName"), "elapsedPeriodsFileName must reflect the conversion of dateInCurrentPeriod");
    }

    // -----------------------------------------------------------------------
    @Test
    void nullDateInCurrentPeriodLeadsToNPE() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_599_999_000_000L;
        long newNextCheck = 1_600_001_000_000L;
        // Ensure dateInCurrentPeriod stays null (default from @BeforeEach).
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        assertThrows(NullPointerException.class, () -> policySpy.isTriggeringEvent(new File("/tmp/log.txt"), null), "Method should throw NPE when dateInCurrentPeriod is null");
    }
}

@ExtendWith(MockitoExtension.class)
class FileNamePattern {

    /**
     * The policy under test – we use a spy so we can stub protected methods.
     */
    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policySpy;

    /**
     * Mock of the rolling policy that provides the file‑name pattern.
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    /**
     * Mock of the pattern object used inside the rolling policy.
     */
    @Mock
    private FileNamePattern mockFileNamePattern;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a real instance and then spy it so we can stub protected helpers.
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> realPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policySpy = Mockito.spy(realPolicy);
        // Inject the mocked TimeBasedRollingPolicy into the policy (field name is "tbrp").
        setField(policySpy, "tbrp", mockTbrp);
        // Inject the mocked FileNamePattern into the rolling policy (field name is "fileNamePatternWithoutCompSuffix").
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockFileNamePattern);
        // The convert method should return a deterministic string.
        when(mockFileNamePattern.convert(any(Instant.class))).thenReturn("rolledFileName.log");
        // Initialise the atomicNextCheck field to a known value (will be overwritten per test).
        setField(policySpy, "atomicNextCheck", new AtomicLong(0L));
        // Ensure the dateInCurrentPeriod field is null before each test.
        setField(policySpy, "dateInCurrentPeriod", null);
    }

    @AfterEach
    void teardownAfterEach() {
        policySpy = null;
    }

//     String convert(Instant instant);

    // -----------------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = getDeclaredField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = getDeclaredField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field getDeclaredField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    /**
     * When the current time is greater than or equal to the stored next‑check time,
     * the policy should trigger a rollover.
     */
    @Test
    void whenCurrentTimeExceedsNextCheck_thenTriggeringEventReturnsTrue() throws Exception {
        long currentTime = 2_000L;
        long nextCheck = 1_000L;
        long newNextCheck = 3_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("dummy.log"), new Object());
        assertTrue(result);
        assertEquals(newNextCheck, atomicNextCheck.get());
        assertEquals("rolledFileName.log", getField(policySpy, "elapsedPeriodsFileName"));
        Instant dateInCurrentPeriod = (Instant) getField(policySpy, "dateInCurrentPeriod");
        assertNotNull(dateInCurrentPeriod);
        assertEquals(Instant.ofEpochMilli(currentTime), dateInCurrentPeriod);
    }

    /**
     * When the current time is smaller than the stored next‑check time,
     * the policy must not trigger a rollover.
     */
    @Test
    void whenCurrentTimeBeforeNextCheck_thenTriggeringEventReturnsFalse() throws Exception {
        long currentTime = 1_500L;
        long nextCheck = 2_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        boolean result = policySpy.isTriggeringEvent(new File("dummy.log"), new Object());
        assertFalse(result);
        assertEquals(nextCheck, atomicNextCheck.get());
        assertNull(getField(policySpy, "elapsedPeriodsFileName"));
    }

    // -----------------------------------------------------------------------
    @Test
    void afterFirstTriggerSecondCallWithSameTimeReturnsFalse() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long initialNextCheck = 1_599_999_000_000L;
        long advancedNextCheck = 1_600_003_600_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(initialNextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(advancedNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean firstResult = policySpy.isTriggeringEvent(new File("/tmp/log.txt"), null);
        assertTrue(firstResult);
        // second call with same time
        doReturn(currentTime).when(policySpy).getCurrentTime();
        boolean secondResult = policySpy.isTriggeringEvent(new File("/tmp/log.txt"), null);
        assertFalse(secondResult);
        assertEquals(advancedNextCheck, atomicNextCheck.get());
    }

    // -----------------------------------------------------------------------
    @Test
    void nullActiveFileStillTriggersWhenTimeConditionMet() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_599_999_000_000L;
        long newNextCheck = 1_600_001_000_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(null, new Object());
        assertTrue(result);
        assertEquals(newNextCheck, atomicNextCheck.get());
    }

    // -----------------------------------------------------------------------
    @Test
    void nullEventParameterStillTriggersWhenTimeConditionMet() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_600_000_000_000L;
        long newNextCheck = 1_600_002_000_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("/var/log/app.log"), null);
        assertTrue(result);
        assertEquals(newNextCheck, atomicNextCheck.get());
    }

    // -----------------------------------------------------------------------
    @Test
    void longMaxValueTimestampTriggersWithoutException() throws Exception {
        long currentTime = Long.MAX_VALUE;
        long nextCheck = Long.MAX_VALUE - 1;
        long newNextCheck = Long.MAX_VALUE;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        assertDoesNotThrow(() -> {
            boolean result = policySpy.isTriggeringEvent(new File("/tmp/overflow.log"), null);
            assertTrue(result);
        });
    }

    // -----------------------------------------------------------------------
    @Test
    void negativeTimestampTriggersCorrectly() throws Exception {
        long currentTime = -1_000_000L;
        long nextCheck = -1_500_000L;
        long newNextCheck = -500_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("/tmp/early.log"), null);
        assertTrue(result);
        assertEquals(newNextCheck, atomicNextCheck.get());
    }

    // -----------------------------------------------------------------------
    @Test
    void elapsedPeriodsFileNameIsDerivedFromStoredInstant() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_599_999_000_000L;
        long newNextCheck = 1_600_001_000_000L;
        Instant storedInstant = Instant.parse("2023-01-01T00:00:00Z");
        setField(policySpy, "dateInCurrentPeriod", storedInstant);
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        when(mockFileNamePattern.convert(storedInstant)).thenReturn("app-2023-01-01.log");
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        boolean result = policySpy.isTriggeringEvent(new File("/tmp/pattern.log"), null);
        assertTrue(result);
        assertEquals("app-2023-01-01.log", getField(policySpy, "elapsedPeriodsFileName"));
    }

    // -----------------------------------------------------------------------
    @Test
    void nullDateInCurrentPeriodLeadsToNPE() throws Exception {
        long currentTime = 1_600_000_000_000L;
        long nextCheck = 1_599_999_000_000L;
        long newNextCheck = 1_600_001_000_000L;
        AtomicLong atomicNextCheck = (AtomicLong) getField(policySpy, "atomicNextCheck");
        atomicNextCheck.set(nextCheck);
        doReturn(currentTime).when(policySpy).getCurrentTime();
        doReturn(newNextCheck).when(policySpy).computeNextCheck(currentTime);
        assertThrows(NullPointerException.class, () -> policySpy.isTriggeringEvent(new File("/tmp/log.txt"), null));
    }
}