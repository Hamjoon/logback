package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class TestPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {
        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            // No triggering logic required for the tests – return false.
            return false;
        }
    }

    /**
     * Helper that creates a {@link TimeBasedRollingPolicy} instance and injects
     * the required {@code fileNamePattern} and {@code fileNamePatternWithoutCompSuffix}
     * fields via reflection.  The concrete {@code FileNamePattern} class from
     * Logback is used so that the real {@code DateTokenConverter} logic is exercised.
     */
    private static <E> TimeBasedRollingPolicy<E> createRollingPolicy(String pattern) throws Exception {
        TimeBasedRollingPolicy<E> policy = new TimeBasedRollingPolicy<>();

        // The real Logback class is {@code ch.qos.logback.core.rolling.FileNamePattern}.
        // It has a constructor {@code FileNamePattern(String pattern)} (the second argument
        // – a {@code Context} – is optional for our purposes).
        Class<?> fileNamePatternClass = Class.forName("ch.qos.logback.core.rolling.FileNamePattern");
        Object fileNamePattern = fileNamePatternClass.getConstructor(String.class).newInstance(pattern);
        Object fileNamePatternWithoutComp = fileNamePatternClass.getConstructor(String.class).newInstance(pattern);

        // Inject the two fields.
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(policy, fileNamePattern);

        Field fPatternNoComp = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fPatternNoComp.setAccessible(true);
        fPatternNoComp.set(policy, fileNamePatternWithoutComp);

        // The property that {@code start()} checks – we keep it {@code null} for the
        // happy‑path tests.
        Field fParents = TimeBasedRollingPolicy.class.getDeclaredField("parentsRawFileProperty");
        fParents.setAccessible(true);
        fParents.set(policy, null);

        return policy;
    }

    @Test
    public void testGetCurrentTimeUsesSystemClockWhenNotForced() {
        TestPolicy<Object> policy = new TestPolicy<>();
        long before = System.currentTimeMillis() - 10; // a small safety margin
        long now = policy.getCurrentTime();
        long after = System.currentTimeMillis() + 10;
        assertTrue("Current time should be between the surrounding system timestamps", now >= before && now <= after);
    }

    @Test
    public void testSetCurrentTimeOverridesSystemClock() {
        TestPolicy<Object> policy = new TestPolicy<>();
        long forced = 1_234_567_890L;
        policy.setCurrentTime(forced);
        assertEquals(forced, policy.getCurrentTime());
        // Reset to default behaviour for good measure
        policy.setCurrentTime(-1);
        assertNotEquals(forced, policy.getCurrentTime());
    }

    @Test
    public void testWithErrorsAndIsErrorFree() {
        TestPolicy<Object> policy = new TestPolicy<>();
        assertTrue("Policy should be error‑free initially", policy.isErrorFree());
        policy.withErrors();
        assertFalse("Policy should report errors after withErrors()", policy.isErrorFree());
    }

    @Test
    public void testSetDateInCurrentPeriodAndCurrentPeriodsFileNameWithoutCompressionSuffix()
            throws Exception {
        TestPolicy<Object> policy = new TestPolicy<>();

        // Prepare a rolling policy with a simple date‑based pattern.
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy("%d{yyyy-MM-dd}.log");
        // Inject the rolling policy into the test instance.
        Field fTbrp = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("tbrp");
        fTbrp.setAccessible(true);
        fTbrp.set(policy, tbrp);

        // Choose a known instant (2020‑01‑02 00:00:00 UTC).
        Instant known = Instant.parse("2020-01-02T00:00:00Z");
        policy.setDateInCurrentPeriod(known.toEpochMilli());

        String fileName = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("2020-01-02.log", fileName);
    }

    @Test
    public void testComputeNextCheckUsesRollingCalendar() throws Exception {
        TestPolicy<Object> policy = new TestPolicy<>();

        // Build a RollingCalendar that rolls on a daily basis.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Force the timezone to UTC to make the expected value deterministic.
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));
        // Inject the calendar.
        Field fRc = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        fRc.setAccessible(true);
        fRc.set(policy, rc);

        // Use a known timestamp (2021‑03‑14 10:15:30 UTC).
        long ts = Instant.parse("2021-03-14T10:15:30Z").toEpochMilli();

        long nextCheck = policy.computeNextCheck(ts);

        // The next triggering date for a daily calendar is the start of the next day.
        Instant expected = Instant.parse("2021-03-15T00:00:00Z");
        assertEquals(expected.toEpochMilli(), nextCheck);
    }

    @Test
    public void testStartThrowsWhenPrimaryDateTokenConverterIsMissing() throws Exception {
        TestPolicy<Object> policy = new TestPolicy<>();

        // Create a stub FileNamePattern whose primary token converter returns null.
        Class<?> fileNamePatternClass = Class.forName("ch.qos.logback.core.rolling.FileNamePattern");
        Object stubPattern = java.lang.reflect.Proxy.newProxyInstance(
                fileNamePatternClass.getClassLoader(),
                new Class[]{fileNamePatternClass},
                (proxy, method, args) -> {
                    if ("getPrimaryDateTokenConverter".equals(method.getName())) {
                        return null; // Simulate missing token converter
                    }
                    // For any other method, delegate to a real instance with a harmless pattern.
                    Object real = fileNamePatternClass.getConstructor(String.class).newInstance("%d{yyyy-MM-dd}.log");
                    return method.invoke(real, args);
                });

        // Prepare a rolling policy and inject the stub pattern.
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(tbrp, stubPattern);

        // Also inject a dummy fileNamePatternWithoutCompSuffix (required by the
        // policy but never used in this test).
        Field fPatternNoComp = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fPatternNoComp.setAccessible(true);
        fPatternNoComp.set(tbrp, stubPattern);

        // Attach the rolling policy to the test instance.
        Field fTbrp = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("tbrp");
        fTbrp.setAccessible(true);
        fTbrp.set(policy, tbrp);

        try {
            policy.start();
            fail("Expected IllegalStateException because the primary DateTokenConverter is missing");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("does not contain a valid DateToken"));
        }
    }

    @Test
    public void testStopResetsStartedFlag() {
        TestPolicy<Object> policy = new TestPolicy<>();
        // The base class never flips the flag to true, but we can set it manually
        // via reflection to verify that {@code stop()} resets it.
        try {
            Field fStarted = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("started");
            fStarted.setAccessible(true);
            fStarted.setBoolean(policy, true);

            assertTrue(policy.isStarted());
            policy.stop();
            assertFalse(policy.isStarted());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testGetElapsedPeriodsFileNameReturnsStoredValue() throws Exception {
        TestPolicy<Object> policy = new TestPolicy<>();
        // Directly set the private field.
        Field fElapsed = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("elapsedPeriodsFileName");
        fElapsed.setAccessible(true);
        fElapsed.set(policy, "myElapsedFile.log");

        assertEquals("myElapsedFile.log", policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testSetTimeBasedRollingPolicyGetter() throws Exception {
        TestPolicy<Object> policy = new TestPolicy<>();
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        policy.setTimeBasedRollingPolicy(tbrp);
        // Verify via reflection that the internal reference was set.
        Field fTbrp = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("tbrp");
        fTbrp.setAccessible(true);
        assertSame(tbrp, fTbrp.get(policy));
    }

    @Test
    public void testGetArchiveRemoverReturnsCurrentValue() throws Exception {
        TestPolicy<Object> policy = new TestPolicy<>();

        // By default the field is null.
        assertNull(policy.getArchiveRemover());

        // Inject a dummy ArchiveRemover implementation.
        ArchiveRemover dummyRemover = new ArchiveRemover() {
            @Override public void clean(Instant instant) {}
            @Override public void setMaxHistory(int maxHistory) {}
            @Override public void setTotalSizeCap(long totalSizeCap) {}
            @Override public java.util.concurrent.Future<?> cleanAsynchronously(Instant now) { return null; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        Field fRemover = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("archiveRemover");
        fRemover.setAccessible(true);
        fRemover.set(policy, dummyRemover);

        assertSame(dummyRemover, policy.getArchiveRemover());
    }
}
