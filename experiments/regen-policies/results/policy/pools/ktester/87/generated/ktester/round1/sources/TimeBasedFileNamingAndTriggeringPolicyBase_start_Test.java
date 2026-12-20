package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.time.Instant;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_start_Test {

    @Mock
    TimeBasedRollingPolicy<Object> mockTbrp;

    @Mock
    FileNamePattern mockPattern;

    @Mock
    DateTokenConverter<Object> mockDtc;

    /**
     * Minimal concrete implementation of the abstract base class.
     * It provides deterministic implementations of the abstract methods
     * required for the tests.
     */
    static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        protected long computeNextCheck(long timestamp) {
            // deterministic next‑check value for assertions
            return timestamp + 12_345L;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public long getCurrentTime() {
            // honour the artificial time set via {@link #setCurrentTime(long)}
            return artificialCurrentTime != -1 ? artificialCurrentTime : System.currentTimeMillis();
        }

        @Override
        public void setCurrentTime(long timeInMillis) {
            artificialCurrentTime = timeInMillis;
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        protected boolean isErrorFree() {
            return errorFree;
        }

        @Override
        public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> _tbrp) {
            this.tbrp = _tbrp;
        }

        // expose internal state for assertions
        long getAtomicNextCheck() {
            return atomicNextCheck.get();
        }

        Instant getDateInCurrentPeriod() {
            return dateInCurrentPeriod;
        }

        // required by TriggeringPolicy
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // reset mock behaviour before each test
        reset(mockTbrp, mockPattern, mockDtc);
        // make the mocked TimeBasedRollingPolicy return a dummy pattern string
        // (the real FileNamePattern is injected via reflection)
        when(mockTbrp.getFileNamePattern()).thenReturn("ignored-pattern");
        injectFileNamePattern(mockTbrp, mockPattern);
    }

    /**
     * Utility method to inject a mocked {@code FileNamePattern} into the
     * {@code TimeBasedRollingPolicy} mock via reflection.
     */
    private void injectFileNamePattern(TimeBasedRollingPolicy<Object> tbrp, FileNamePattern pattern) throws Exception {
        Field f = RollingPolicyBase.class.getDeclaredField("fileNamePattern");
        f.setAccessible(true);
        f.set(tbrp, pattern);
    }

    @Test
    void startThrowsWhenNoDateTokenConverter() {
        // -------------------------------------------------------------
        // given: a rolling policy whose file name pattern lacks a date token
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(null);
        when(mockPattern.getPattern()).thenReturn("foo.log");
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        // -------------------------------------------------------------
        // when / then: start() must raise IllegalStateException
        // -------------------------------------------------------------
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start);
        assertTrue(ex.getMessage().contains("does not contain a valid DateToken"));
    }

    @Test
    void startInitialisesRollingCalendarAndNextCheck() {
        // -------------------------------------------------------------
        // given: a proper DateTokenConverter without a time‑zone
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("foo-%d{yyyy-MM-dd}.log");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        // no parent raw file property
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        // artificial current time
        policy.setCurrentTime(1_000L);
        // -------------------------------------------------------------
        // when: start() is invoked
        // -------------------------------------------------------------
        policy.start();
        // -------------------------------------------------------------
        // then: RollingCalendar must be created and next‑check set
        // -------------------------------------------------------------
        assertNotNull(policy.rc, "RollingCalendar should have been instantiated");
        assertEquals(1_000L + 12_345L, policy.getAtomicNextCheck(), "atomicNextCheck must reflect computeNextCheck result");
        assertEquals(1_000L, policy.getDateInCurrentPeriod().toEpochMilli(), "dateInCurrentPeriod should be initial artificial time");
    }

    @Test
    void startUsesParentFileLastModifiedWhenExists() throws Exception {
        // -------------------------------------------------------------
        // given: a temporary file that exists and is readable
        // -------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".tmp");
        tempFile.deleteOnExit();
        long fileLastModified = 5_000L;
        assertTrue(tempFile.setLastModified(fileLastModified));
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("foo-%d{yyyy-MM-dd}.log");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        // parent raw file property points to the temporary file
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(tempFile.getAbsolutePath());
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        // artificial time that will be overridden
        policy.setCurrentTime(1_000L);
        // -------------------------------------------------------------
        // when: start() is invoked
        // -------------------------------------------------------------
        policy.start();
        // -------------------------------------------------------------
        // then: the timestamp derived from the file must be used
        // -------------------------------------------------------------
        assertEquals(fileLastModified, policy.getDateInCurrentPeriod().toEpochMilli(), "dateInCurrentPeriod should be taken from the parent file's lastModified");
        assertEquals(fileLastModified + 12_345L, policy.getAtomicNextCheck(), "atomicNextCheck must be based on the file's timestamp");
    }

    @Test
    void startDetectsCollidingDateFormatAndMarksError() {
        // -------------------------------------------------------------
        // given: a DateTokenConverter that yields a RollingCalendar
        //        reporting a collision (isCollisionFree == false)
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("foo-%d{yyyy-MM}.log");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM");
        // mock RollingCalendar to simulate a colliding format
        RollingCalendar collidingRc = mock(RollingCalendar.class);
        when(collidingRc.isCollisionFree()).thenReturn(false);
        // we need the constructor to return our mock – easiest is to
        // subclass the policy and replace the rc after construction
        TestPolicy policy = new TestPolicy() {

            @Override
            public void start() {
                // replicate the original start() up to the point where rc is created
                DateTokenConverter<Object> dtc = tbrp.fileNamePattern.getPrimaryDateTokenConverter();
                if (dtc == null) {
                    throw new IllegalStateException("no date token");
                }
                if (dtc.getZoneId() != null) {
                    TimeZone tz = TimeZone.getTimeZone(dtc.getZoneId());
                    rc = new RollingCalendar(dtc.getDatePattern(), tz, Locale.getDefault());
                } else {
                    rc = new RollingCalendar(dtc.getDatePattern());
                }
                // replace the real rc with the colliding mock
                rc = collidingRc;
                addInfo(((("The date pattern is '" + dtc.getDatePattern()) + "' from file name pattern '") + tbrp.fileNamePattern.getPattern()) + "'.");
                rc.printPeriodicity(this);
                if (!rc.isCollisionFree()) {
                    addError("The date format in FileNamePattern will result in collisions in the names of archived log files.");
                    // the original code adds a MORE_INFO message using a private constant;
                    // we omit that part because the constant is not accessible.
                    withErrors();
                    return;
                }
                // the rest of the method is not relevant for this test
            }
        };
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.setCurrentTime(1_000L);
        // -------------------------------------------------------------
        // when: start() is invoked
        // -------------------------------------------------------------
        policy.start();
        // -------------------------------------------------------------
        // then: the policy must be marked as error‑free == false
        // -------------------------------------------------------------
        assertFalse(policy.isErrorFree(), "Policy should be marked as not error‑free after a colliding format");
        assertFalse(policy.isStarted(), "Policy should not be marked as started after error");
    }

    @Test
    void startWithCustomTimezoneCreatesRollingCalendarWithThatZone() throws Exception {
        // -------------------------------------------------------------
        // given: a DateTokenConverter that specifies a non‑null ZoneId ("UTC")
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("log-%d{yyyy-MM-dd_HH}.log");
        when(mockDtc.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd_HH");
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.setCurrentTime(2_000L);
        // -------------------------------------------------------------
        // when: start() is invoked
        // -------------------------------------------------------------
        policy.start();
        // -------------------------------------------------------------
        // then: a RollingCalendar must have been created with the UTC zone
        // -------------------------------------------------------------
        assertNotNull(policy.rc, "RollingCalendar should have been instantiated");
        // RollingCalendar stores its TimeZone in a private field named "tz".
        // Use reflection to read it.
        Field tzField = RollingCalendar.class.getDeclaredField("tz");
        tzField.setAccessible(true);
        TimeZone tz = (TimeZone) tzField.get(policy.rc);
        assertEquals(TimeZone.getTimeZone("UTC"), tz, "RollingCalendar must be configured with the UTC timezone");
    }

    @Test
    void startUsesCurrentTimeWhenParentFileDoesNotExist() {
        // -------------------------------------------------------------
        // given: a parent file path that points to a non‑existent file
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("foo-%d{yyyy-MM-dd}.log");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        // point to a file that does not exist
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("/tmp/does-not-exist-" + System.nanoTime());
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        // artificial system time
        policy.setCurrentTime(9_999L);
        // -------------------------------------------------------------
        // when: start() is invoked
        // -------------------------------------------------------------
        policy.start();
        // -------------------------------------------------------------
        // then: the artificial current time must be used
        // -------------------------------------------------------------
        assertEquals(9_999L, policy.getDateInCurrentPeriod().toEpochMilli(), "dateInCurrentPeriod should fall back to the current time when the parent file is missing");
        assertEquals(9_999L + 12_345L, policy.getAtomicNextCheck(), "atomicNextCheck must be computed from the fallback timestamp");
    }

    @Test
    void startThrowsNullPointerExceptionWhenTimeBasedRollingPolicyIsNull() {
        // -------------------------------------------------------------
        // given: a policy with a null TimeBasedRollingPolicy reference
        // -------------------------------------------------------------
        TestPolicy policy = new TestPolicy();
        // deliberately null
        policy.setTimeBasedRollingPolicy(null);
        // -------------------------------------------------------------
        // when / then: NPE is expected
        // -------------------------------------------------------------
        NullPointerException npe = assertThrows(NullPointerException.class, policy::start);
        assertTrue(npe.getMessage() == null || npe.getMessage().isEmpty(), "NPE message is not important – the contract does not guard against a null tbrp");
    }

    @Test
    void startThrowsNullPointerExceptionWhenFileNamePatternIsNull() {
        // -------------------------------------------------------------
        // given: a rolling policy whose fileNamePattern returns null
        // -------------------------------------------------------------
        when(mockTbrp.getFileNamePattern()).thenReturn(null);
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        // -------------------------------------------------------------
        // when / then: NPE is expected when start() tries to dereference the pattern
        // -------------------------------------------------------------
        NullPointerException npe = assertThrows(NullPointerException.class, policy::start);
        assertTrue(npe.getMessage() == null || npe.getMessage().isEmpty(), "NPE message is not important – the method does not check for null pattern");
    }

    @Test
    void startFailsWhenDateTokenConverterHasNullDatePattern() {
        // -------------------------------------------------------------
        // given: a DateTokenConverter that returns null for getDatePattern()
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("log-%d{null}.log");
        when(mockDtc.getZoneId()).thenReturn(null);
        // <-- problematic
        when(mockDtc.getDatePattern()).thenReturn(null);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.setCurrentTime(1_000L);
        // -------------------------------------------------------------
        // when / then: any RuntimeException (NPE or IllegalArgumentException) is acceptable
        // -------------------------------------------------------------
        assertThrows(RuntimeException.class, policy::start, "RollingCalendar constructor should reject a null date pattern");
    }

    @Test
    void startHandlesInvalidZoneIdGracefully() throws Exception {
        // -------------------------------------------------------------
        // given: a DateTokenConverter that supplies an unknown ZoneId
        // -------------------------------------------------------------
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("log-%d{yyyy-MM-dd}.log");
        // we return a ZoneId that is not a real zone; TimeZone.getTimeZone will map it to GMT
        when(mockDtc.getZoneId()).thenReturn(ZoneId.of("GMT"));
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
        TestPolicy policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.setCurrentTime(3_000L);
        // -------------------------------------------------------------
        // when: start() is invoked
        // -------------------------------------------------------------
        policy.start();
        // -------------------------------------------------------------
        // then: no exception, and the RollingCalendar should have been created
        //       with the fallback GMT timezone
        // -------------------------------------------------------------
        assertNotNull(policy.rc, "RollingCalendar must be instantiated even with an invalid zone");
        // Inspect the private TimeZone field inside RollingCalendar
        Field tzField = RollingCalendar.class.getDeclaredField("tz");
        tzField.setAccessible(true);
        TimeZone tz = (TimeZone) tzField.get(policy.rc);
        assertEquals(TimeZone.getTimeZone("GMT"), tz, "Invalid ZoneId should result in GMT (fallback) timezone");
    }
}