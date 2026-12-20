package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.TimeZone;
import java.util.List;

class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_Test {

    // Time constants used by the tests
    private static final long MILLIS_IN_MINUTE = 60L * 1000L;

    private static final long MILLIS_IN_HOUR = 60L * MILLIS_IN_MINUTE;

    // Core Logback objects required for the policy to work
    private Context context;

    private RollingFileAppender<Object> rollingFileAppender;

    private TimeBasedRollingPolicy<Object> timeBasedRollingPolicy;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy;

//     private StatusChecker statusChecker;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Logback context for each test
        context = new ContextBase();
        // Create the components that participate in the rolling mechanism
        rollingFileAppender = new RollingFileAppender<>();
        timeBasedRollingPolicy = new TimeBasedRollingPolicy<>();
        namingPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // Wire the components together – this mirrors the configuration performed in
        // the original Logback test suite.
        rollingFileAppender.setContext(context);
        timeBasedRollingPolicy.setContext(context);
        namingPolicy.setContext(context);
        rollingFileAppender.setRollingPolicy(timeBasedRollingPolicy);
        timeBasedRollingPolicy.setParent(rollingFileAppender);
        timeBasedRollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
        namingPolicy.setTimeBasedRollingPolicy(timeBasedRollingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the policy to release any resources (e.g., scheduled tasks)
        if (namingPolicy.isStarted()) {
            namingPolicy.stop();
        }
        if (timeBasedRollingPolicy.isStarted()) {
            timeBasedRollingPolicy.stop();
        }
    }

    /**
     * Helper that uses reflection to set the protected {@code elapsedPeriodsFileName}
     * field on the supplied policy instance.
     */
    private void setElapsedPeriodsFileName(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy, String value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
        f.setAccessible(true);
        f.set(policy, value);
    }

    /**
     * Helper that invokes the protected {@code withErrors()} method via reflection.
     */
    private void invokeWithErrors(TimeBasedFileNamingAndTriggeringPolicyBase<?> policy) throws Exception {
        Method m = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredMethod("withErrors");
        m.setAccessible(true);
        m.invoke(policy);
    }

    @Test
    void elapsedPeriodsFileName_beforeStart_isNull() {
        // Before any start() call the policy should not have computed an elapsed file name.
        assertNull(namingPolicy.getElapsedPeriodsFileName(), "Elapsed periods file name should be null before the policy is started");
    }

    @Test
    void singleDatePattern_elapsedPeriodsFileNameIsComputedCorrectly() {
        // Tuesday December 20th 17:59:01 CET 2011
        // epoch millis for the above instant
        long startTime = 1324400341553L;
        // Configure a simple pattern containing a single date token
        timeBasedRollingPolicy.setFileNamePattern("foo-%d{yyyy-MM'T'mm}.log");
        namingPolicy.setCurrentTime(startTime);
        // starts the rolling policy (which also starts the naming policy)
        timeBasedRollingPolicy.start();
        // Move forward one minute – this should cause a period change and thus a trigger
        namingPolicy.setCurrentTime(startTime + MILLIS_IN_MINUTE);
        boolean triggered = namingPolicy.isTriggeringEvent(null, null);
        assertTrue(triggered, "Policy should have triggered on minute boundary");
        // Verify the elapsed periods file name matches the expected pattern
        String elapsed = namingPolicy.getElapsedPeriodsFileName();
        assertEquals("foo-2011-12T59.log", elapsed, "Elapsed periods file name does not match expected single‑date format");
    }

    @Test
    void multiDatePattern_elapsedPeriodsFileNameIsComputedCorrectly() {
        // Tuesday December 20th 17:59:01 CET 2011
        long startTime = 1324400341553L;
        // Pattern contains two date tokens (one in a directory, one in the file name)
        timeBasedRollingPolicy.setFileNamePattern("foo-%d{yyyy-MM, AUX}/%d{mm}.log");
        timeBasedRollingPolicy.start();
        namingPolicy.setCurrentTime(startTime);
        namingPolicy.start();
        // Advance one minute – this should trigger a rollover
        namingPolicy.setCurrentTime(startTime + MILLIS_IN_MINUTE);
        boolean triggered = namingPolicy.isTriggeringEvent(null, null);
        assertTrue(triggered, "Policy should have triggered on minute boundary");
        String elapsed = namingPolicy.getElapsedPeriodsFileName();
        assertEquals("foo-2011-12/59.log", elapsed, "Elapsed periods file name does not match expected multi‑date format");
    }

    @Test
    void timeZoneInPattern_elapsedPeriodsFileNameIsComputedCorrectly() {
        // Tuesday December 20th 17:59:01 CET 2011
        long startTime = 1324400341553L;
        // Pattern includes an explicit time‑zone offset (GMT+5)
        timeBasedRollingPolicy.setFileNamePattern("foo-%d{yyyy-MM-dd, GMT+5}.log");
        timeBasedRollingPolicy.start();
        namingPolicy.setCurrentTime(startTime);
        namingPolicy.start();
        // Advance 1 minute + 2 hours (to cross the GMT+5 day boundary)
        namingPolicy.setCurrentTime(startTime + MILLIS_IN_MINUTE + 2 * MILLIS_IN_HOUR);
        boolean triggered = namingPolicy.isTriggeringEvent(null, null);
        assertTrue(triggered, "Policy should have triggered after time‑zone adjusted period change");
        String elapsed = namingPolicy.getElapsedPeriodsFileName();
        assertEquals("foo-2011-12-20.log", elapsed, "Elapsed periods file name does not respect the specified time‑zone");
    }

    @Test
    void noUnexpectedStatusMessagesDuringNormalOperation() {
        // Verify that the normal flow of the previous tests does not generate WARN/ERROR statuses.
        // This test re‑uses the single‑date scenario.
        long startTime = 1324400341553L;
        timeBasedRollingPolicy.setFileNamePattern("foo-%d{yyyy-MM'T'mm}.log");
        namingPolicy.setCurrentTime(startTime);
        timeBasedRollingPolicy.start();
        namingPolicy.setCurrentTime(startTime + MILLIS_IN_MINUTE);
        namingPolicy.isTriggeringEvent(null, null);
        namingPolicy.getElapsedPeriodsFileName();
        // The status manager should contain no WARN or ERROR entries.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().noneMatch(s -> s.getLevel() == Status.WARN), "No WARN status should be present");
        assertTrue(statuses.stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No ERROR status should be present");
    }

    @Test
    void getElapsedPeriodsFileName_reflection_null() throws Exception {
        // Explicitly set the field to null via reflection and verify the getter returns null.
        setElapsedPeriodsFileName(namingPolicy, null);
        assertNull(namingPolicy.getElapsedPeriodsFileName(), "Getter should return null after the field is set to null via reflection");
    }

    @Test
    void getElapsedPeriodsFileName_reflection_variousValues() throws Exception {
        // A collection of distinct values we want to set and read back.
        String[] testValues = { "log-2023-12-15.zip", "", "periodic-file.log", "日志 2023-12-15 .log" };
        for (String expected : testValues) {
            setElapsedPeriodsFileName(namingPolicy, expected);
            String actual = namingPolicy.getElapsedPeriodsFileName();
            assertEquals(expected, actual, "Getter should return the exact value that was set via reflection");
        }
    }

    @Test
    void getElapsedPeriodsFileName_computedAfterStart() {
        // Ensure deterministic timezone handling for the test.
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Pattern that yields a simple file name based on the date.
            timeBasedRollingPolicy.setFileNamePattern("app-%d{yyyy-MM-dd}.log");
            // Epoch for 2023‑01‑02 00:00:00 UTC
            long artificialNow = 1672617600000L;
            namingPolicy.setCurrentTime(artificialNow);
            // Starting the rolling policy also starts the naming policy.
            timeBasedRollingPolicy.start();
            // After start the policy should have computed the name for the *previous* period.
            String elapsed = namingPolicy.getElapsedPeriodsFileName();
            assertEquals("app-2023-01-01.log", elapsed, "After start() the elapsedPeriodsFileName must represent the previous period");
        } finally {
            // Restore the original default timezone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }

    @Test
    void getElapsedPeriodsFileName_withErrorsDoesNotChangeValue() throws Exception {
        // Set a known value, simulate an error condition, then verify the getter is unchanged.
        String knownValue = "error-test.log";
        setElapsedPeriodsFileName(namingPolicy, knownValue);
        // Invoke the protected withErrors() method.
        invokeWithErrors(namingPolicy);
        // The getter should still return the original value.
        assertEquals(knownValue, namingPolicy.getElapsedPeriodsFileName(), "Getter must retain its value after withErrors() is called");
    }

    @Test
    void getElapsedPeriodsFileName_afterStopDoesNotClearValue() throws Exception {
        // Assign a value, stop the policy, and ensure the getter still returns the value.
        String stopValue = "stop-test.log";
        setElapsedPeriodsFileName(namingPolicy, stopValue);
        // Stopping the policy should not clear the field.
        namingPolicy.stop();
        assertEquals(stopValue, namingPolicy.getElapsedPeriodsFileName(), "Getter should still return the value after stop() is invoked");
    }

    @Test
    void getElapsedPeriodsFileName_reflection_unicodeString() throws Exception {
        // Unicode and spaces should survive unchanged.
        String unicode = "日志 2023-12-15 .log";
        setElapsedPeriodsFileName(namingPolicy, unicode);
        assertEquals(unicode, namingPolicy.getElapsedPeriodsFileName(), "Getter must preserve Unicode characters and spaces exactly");
    }
}