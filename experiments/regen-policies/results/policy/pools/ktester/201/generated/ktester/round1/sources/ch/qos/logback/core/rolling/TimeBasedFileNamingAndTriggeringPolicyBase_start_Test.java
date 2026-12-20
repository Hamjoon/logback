package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import java.util.TimeZone;
import java.util.List;
import ch.qos.logback.core.FileAppender;
import java.util.concurrent.atomic.AtomicLong;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_start_Test {

    private ContextBase context;

    private TimeBasedRollingPolicy<Object> tbrp;

    private TestPolicy policy;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /**
         * Simple {@code computeNextCheck} implementation – can be overridden in tests.
         */
        @Override
        protected long computeNextCheck(long timestamp) {
            return timestamp + 1_000L;
        }

        /**
         * Required abstract method – not used in these tests.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // The triggering logic is irrelevant for the start‑up tests.
            return false;
        }

        /**
         * Expose the protected {@code atomicNextCheck} for assertions.
         */
        long getAtomicNextCheck() {
            return atomicNextCheck.get();
        }

        /**
         * Expose the protected {@code dateInCurrentPeriod} for assertions.
         */
        Instant getDateInCurrentPeriod() {
            return dateInCurrentPeriod;
        }

        /**
         * Expose the protected {@code rc} for verification of its configuration.
         */
        RollingCalendar getRollingCalendar() {
            return rc;
        }

        /**
         * Expose the protected {@code errorFree} flag.
         */
        boolean isErrorFreeFlag() {
            return errorFree;
        }

        /**
         * The original {@code start()} implementation in {@link TimeBasedFileNamingAndTriggeringPolicyBase}
         * assumes that the policy is attached to a {@link FileAppender} (the {@code parent} field). In the
         * unit‑test environment this attachment never happens, which leads to a {@code NullPointerException}
         * when {@code getParentsRawFileProperty()} is invoked. To make the tests independent of the
         * appender, we ensure that a dummy parent is present before delegating to the super implementation.
         */
        @Override
        public void start() {
            // Ensure a non‑null parent so that RollingPolicyBase.getParentsRawFileProperty()
            // does not throw NPE. The dummy parent returns {@code null} for rawFileProperty(),
            // which is the same behaviour as a missing parent in the real code.
            try {
                Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
                parentField.setAccessible(true);
                Object currentParent = parentField.get(this);
                if (currentParent == null) {
                    @SuppressWarnings("unchecked")
                    FileAppender<Object> dummyAppender = mock(FileAppender.class);
                    // rawFileProperty() is protected in FileAppender; Mockito can still stub it.
                    when(dummyAppender.rawFileProperty()).thenReturn(null);
                    parentField.set(this, dummyAppender);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            super.start();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal Logback context.
        context = new ContextBase();
        // First TimeBasedRollingPolicy – used only to initialise the pattern.
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        tbrp.start();
        // Our concrete policy under test.
        policy = new TestPolicy();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);
        // Re‑initialise everything for the actual test runs.
        context = new ContextBase();
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.start();
        policy = new TestPolicy();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        if (policy.isStarted()) {
            policy.stop();
        }
        tbrp.stop();
    }

    /**
     * Sets the artificial current time that {@code getCurrentTime()} will return.
     */
    private void setArtificialCurrentTime(long millis) {
        policy.setCurrentTime(millis);
    }

    /**
     * Replaces the {@code RollingCalendar} created inside {@code start()} with a mock.
     */
    private MockedConstruction<RollingCalendar> mockRollingCalendar(boolean collisionFree, java.util.TimeZone expectedTz) {
        return mockConstruction(RollingCalendar.class, (mock, ctx) -> {
            when(mock.isCollisionFree()).thenReturn(collisionFree);
            if (expectedTz != null) {
                // constructor arguments are captured in ctx.arguments()
                List<?> args = ctx.arguments();
                // args[0] = datePattern, args[1] = TimeZone, args[2] = Locale
                TimeZone actualTz = (TimeZone) args.get(1);
                assertEquals(expectedTz, actualTz, "RollingCalendar should be created with the expected TimeZone");
            }
        });
    }

    /**
     * Creates a temporary file with the given last‑modified timestamp and readability.
     */
    private File createTempFile(long lastModified, boolean readable) throws Exception {
        File f = File.createTempFile("logback-test-", ".log");
        f.deleteOnExit();
        assertTrue(f.setLastModified(lastModified), "Unable to set lastModified on temp file");
        assertTrue(f.setReadable(readable), "Unable to set readable flag on temp file");
        return f;
    }

    /**
     * Helper that uses reflection to set the private {@code parentsRawFileProperty}
     * field of {@link TimeBasedRollingPolicy}. The public setter is not available
     * in the version of Logback used for this kata.
     */
    private void setParentsRawFileProperty(String value) {
        try {
            Field f = TimeBasedRollingPolicy.class.getDeclaredField("parentsRawFileProperty");
            f.setAccessible(true);
            f.set(tbrp, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that {@code start()} correctly initialises the internal state
     * when a valid date token is present.
     */
    @Test
    void startInitialisesStateWhenPatternIsValid() {
        long fixedNow = 1_600_000_000_000L;
        policy.setCurrentTime(fixedNow);
        policy.start();
        assertEquals(fixedNow + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck should be set to computeNextCheck(timestamp)");
        assertEquals(Instant.ofEpochMilli(fixedNow), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod should be initialised from the current time");
    }

    /**
     * Verifies that {@code start()} throws an {@link IllegalStateException}
     * when the supplied {@code FileNamePattern} does not contain a date token.
     */
    @Test
    void startThrowsWhenPatternLacksDateToken() {
        tbrp.stop();
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setFileNamePattern("no-date-token.log");
        tbrp.start();
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setCurrentTime(123L);
        IllegalStateException ise = assertThrows(IllegalStateException.class, policy::start, "start() must fail when the pattern does not contain a DateToken");
        assertTrue(ise.getMessage().contains("does not contain a valid DateToken"), "Exception message should mention the missing DateToken");
    }

    @Test
    void missingDateToken_throwsIllegalStateException() {
        tbrp.stop();
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setFileNamePattern("no-date-token.log");
        tbrp.start();
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setCurrentTime(123L);
        IllegalStateException ise = assertThrows(IllegalStateException.class, policy::start, "start() must fail when the pattern does not contain a DateToken");
        assertTrue(ise.getMessage().contains("does not contain a valid DateToken"));
    }

    @Test
    void dateTokenWithoutZoneId_normalFlow() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        tbrp.start();
        long fixedNow = 1_600_000_000_000L;
        setArtificialCurrentTime(fixedNow);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            policy.start();
        }
        assertEquals(fixedNow + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck should be timestamp + 1_000");
        assertEquals(Instant.ofEpochMilli(fixedNow), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod must be the artificial current time");
        assertTrue(policy.isErrorFreeFlag(), "Policy should remain error‑free");
    }

    @Test
    void dateTokenWithZoneId_normalFlow() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd_HH, UTC}.txt");
        tbrp.start();
        long fixedNow = 1_610_000_000_000L;
        setArtificialCurrentTime(fixedNow);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, TimeZone.getTimeZone("UTC"))) {
            policy.start();
        }
        assertEquals(fixedNow + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck should be timestamp + 1_000");
        assertEquals(Instant.ofEpochMilli(fixedNow), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod must be the artificial current time");
    }

    @Test
    void collidingDateFormat_earlyReturn() {
        tbrp.setFileNamePattern("log-%d{yyyy}.txt");
        tbrp.start();
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(false, null)) {
            policy.start();
        }
        assertEquals(0L, policy.getAtomicNextCheck(), "atomicNextCheck must remain 0 after early return");
        assertFalse(policy.isErrorFreeFlag(), "errorFree flag should be false after a colliding date format");
    }

    @Test
    void parentRawFileExistsAndReadable_timestampTakenFromFile() throws Exception {
        // 2021‑07‑01T00:00:00Z
        long fileTimestamp = 1_622_548_800_000L;
        File temp = createTempFile(fileTimestamp, true);
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        setParentsRawFileProperty(temp.getAbsolutePath());
        tbrp.start();
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            policy.start();
        }
        assertEquals(Instant.ofEpochMilli(fileTimestamp), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod must be taken from the parent file's lastModified");
        assertEquals(fileTimestamp + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck must be computed from the file timestamp");
    }

    @Test
    void parentRawFileMissing_fallbackToCurrentTime() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        setParentsRawFileProperty("/tmp/does-not-exist.log");
        tbrp.start();
        long now = 1_630_000_000_000L;
        setArtificialCurrentTime(now);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            policy.start();
        }
        assertEquals(Instant.ofEpochMilli(now), policy.getDateInCurrentPeriod(), "When the parent file is missing, current time must be used");
        assertEquals(now + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck must be based on the current time");
    }

    @Test
    void artificialCurrentTime_isUsedForPeriodStart() {
        tbrp.setFileNamePattern("app-%d{yyyy-MM-dd}.log");
        tbrp.start();
        long artificial = 1_650_000_000_000L;
        setArtificialCurrentTime(artificial);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            policy.start();
        }
        assertEquals(Instant.ofEpochMilli(artificial), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod should equal the artificial time supplied");
        assertEquals(artificial + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck must be computed from the artificial timestamp");
    }

    @Test
    void parentRawFileExistsButNotReadable_fallbackToCurrentTime() throws Exception {
        File temp = createTempFile(1_640_000_000_000L, false);
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        setParentsRawFileProperty(temp.getAbsolutePath());
        tbrp.start();
        long now = 1_640_000_100_000L;
        setArtificialCurrentTime(now);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            policy.start();
        }
        assertEquals(Instant.ofEpochMilli(now), policy.getDateInCurrentPeriod(), "When the parent file is not readable, current time must be used");
        assertEquals(now + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck must be based on the current time");
    }

    @Test
    void parentRawFilePropertyEmptyString_fallbackToCurrentTime() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        setParentsRawFileProperty("");
        tbrp.start();
        long now = 1_650_500_000_000L;
        setArtificialCurrentTime(now);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            policy.start();
        }
        assertEquals(Instant.ofEpochMilli(now), policy.getDateInCurrentPeriod(), "Empty parentRawFileProperty should be ignored");
        assertEquals(now + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck must be computed from the current time");
    }

    @Test
    void computeNextCheckReturnsZero_atomicNextCheckReflectsZero() {
        TestPolicy zeroPolicy = new TestPolicy() {

            @Override
            protected long computeNextCheck(long timestamp) {
                return 0L;
            }
        };
        zeroPolicy.setContext(context);
        zeroPolicy.setTimeBasedRollingPolicy(tbrp);
        tbrp.setFileNamePattern("svc-%d{yyyy-MM-dd}.log");
        tbrp.start();
        long now = 1_660_000_000_000L;
        zeroPolicy.setCurrentTime(now);
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, null)) {
            zeroPolicy.start();
        }
        assertEquals(0L, zeroPolicy.getAtomicNextCheck(), "When computeNextCheck returns 0, atomicNextCheck must store 0");
        assertEquals(Instant.ofEpochMilli(now), zeroPolicy.getDateInCurrentPeriod(), "dateInCurrentPeriod should still be initialise dfrom the current time");
    }

    @Test
    void collidingDateFormat_errorFreeFlagBecomesFalse() {
        tbrp.setFileNamePattern("log-%d{yyyy}.txt");
        tbrp.start();
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(false, null)) {
            policy.start();
        }
        assertFalse(policy.isErrorFreeFlag(), "errorFree flag must be false after detecting a colliding date format");
        assertEquals(0L, policy.getAtomicNextCheck(), "atomicNextCheck must remain unchanged (0) after early return");
    }

    @Test
    void dateTokenWithEmptyZoneIdString_treatedAsExplicitZone() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd_HH, }.log");
        tbrp.start();
        long now = 1_670_000_000_000L;
        setArtificialCurrentTime(now);
        // TimeZone.getTimeZone("") yields GMT
        try (MockedConstruction<RollingCalendar> ignored = mockRollingCalendar(true, TimeZone.getTimeZone(""))) {
            policy.start();
        }
        assertEquals(Instant.ofEpochMilli(now), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod must be based on the artificial current time");
        assertEquals(now + 1_000L, policy.getAtomicNextCheck(), "atomicNextCheck must be computed from the artificial timestamp");
    }

    @Test
    void nullTimeBasedRollingPolicy_throwsNPE() {
        policy.setTimeBasedRollingPolicy(null);
        policy.setCurrentTime(123L);
        assertThrows(NullPointerException.class, policy::start, "Calling start() with a null TimeBasedRollingPolicy should throw NPE");
    }
}
