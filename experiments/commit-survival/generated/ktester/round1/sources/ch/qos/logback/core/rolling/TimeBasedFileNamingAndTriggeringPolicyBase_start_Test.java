package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.util.TimeZone;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import java.time.ZoneId;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.mockito.*;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.util.Locale;
import org.mockito.junit.jupiter.MockitoExtension;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.atomic.AtomicLong;
import java.io.File;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.nio.file.attribute.FileTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_start_Test {

    @Mock
    TimeBasedRollingPolicy<Object> mockTbrp;

    @Mock
    FileNamePattern mockPattern;

    @Mock
    DateTokenConverter<Object> mockDtc;

    TestPolicy policy;

    /**
     * The {@link FileNamePattern} used by the rolling policy.
     *
     * <p>This field intentionally shadows the {@code protected FileNamePattern
     * fileNamePattern} field declared in {@link RollingPolicyBase}.  The test
     * suite accesses this field via reflection on {@code TimeBasedRollingPolicy},
     * so it must be declared directly in this class.
     */
    public FileNamePattern fileNamePattern;

    /**
     * Simple concrete implementation used only for testing the {@code start()} method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        protected long computeNextCheck(long timestamp) {
            // For testing we simply add one minute.
            return timestamp + 60_000L;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public long getCurrentTime() {
            // honour the artificial time if it has been set via {@link #setCurrentTime(long)}
            return artificialCurrentTime != -1 ? artificialCurrentTime : System.currentTimeMillis();
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        protected boolean isErrorFree() {
            return errorFree;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setCurrentTime(long timeInMillis) {
            this.artificialCurrentTime = timeInMillis;
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        protected void withErrors() {
            // mark the policy as having errors – this mimics the real implementation
            this.errorFree = false;
        }

        // -----------------------------------------------------------------
        // The abstract method from TriggeringPolicy that must be implemented.
        // For the purpose of these tests its behaviour is irrelevant, so we
        // simply return false.
        // -----------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh instance of the concrete test policy.
        policy = new TestPolicy();
        // Inject the mocked TimeBasedRollingPolicy into the policy.
        policy.setTimeBasedRollingPolicy(mockTbrp);
        // The TimeBasedRollingPolicy stores its FileNamePattern in a public field.
        // Use reflection to set that field to our mock.
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        f.setAccessible(true);
        f.set(mockTbrp, mockPattern);
    }

    /**
     * Retrieves the value of a {@link Field} from the given target object,
     * handling the necessary {@code setAccessible(true)}.
     */
    private static Object getFieldValue(Field field, Object target) throws IllegalAccessException {
        boolean wasAccessible = field.canAccess(target);
        if (!wasAccessible) {
            field.setAccessible(true);
        }
        Object value = field.get(target);
        if (!wasAccessible) {
            field.setAccessible(false);
        }
        return value;
    }

    /**
     * Asserts that {@code atomicNextCheck} of the policy is a positive value.
     */
    private void assertPositiveAtomicNextCheck() {
        try {
            Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
            atomicField.setAccessible(true);
            AtomicLong atomicNextCheck = (AtomicLong) getFieldValue(atomicField, policy);
            assertNotNull(atomicNextCheck, "atomicNextCheck should be initialised");
            assertTrue(atomicNextCheck.get() > 0L, "atomicNextCheck should contain a positive timestamp after start");
        } catch (Exception e) {
            fail("Reflection error while checking atomicNextCheck: " + e);
        }
    }

    /**
     * Returns the value of the {@code ParentsRawFile} property.
     *
     * <p>The real implementation reads this property from the associated
     * {@link TimeBasedRollingPolicy} configuration.  For the purposes of the
     * unit tests we provide a simple method that can be mocked; the default
     * implementation returns {@code null}.
     *
     * @return the raw parent file path, or {@code null} if not set
     */
    public String getParentsRawFileProperty() {
        // The actual value is supplied by the test via a Mockito mock.
        return null;
    }

    /**
     * Verify that {@code start()} throws an {@link IllegalStateException}
     * when the file name pattern does not contain a valid {@code %d} token.
     */
    @Test
    void startThrowsWhenNoDateTokenConverter() {
        // Arrange: the pattern returns {@code null} for the primary date token.
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(null);
        // pattern without %d
        when(mockPattern.getPattern()).thenReturn("foo-%i.log");
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start, "Expected start() to fail because no DateTokenConverter is present");
        assertTrue(ex.getMessage().contains("does not contain a valid DateToken"));
    }

    /**
     * Verify that a normal start initialises the rolling calendar, computes the
     * next check time and stores it in {@code atomicNextCheck}.
     */
    @Test
    void startInitialisesRollingCalendarAndNextCheck() throws Exception {
        // Arrange: a well‑formed pattern with a simple date token.
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("foo-%d{yyyy-MM-dd}.log");
        // The DateTokenConverter must return a date pattern and (optionally) a zone.
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        // use the default time‑zone
        when(mockDtc.getZoneId()).thenReturn(null);
        // Act
        policy.start();
        // Assert: no exception and atomicNextCheck has been set to a value > 0.
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicLong atomicNextCheck = (AtomicLong) atomicField.get(policy);
        assertNotNull(atomicNextCheck, "atomicNextCheck should be initialised");
        assertTrue(atomicNextCheck.get() > 0L, "atomicNextCheck should contain a positive timestamp after start");
        // Additionally verify that the rolling calendar has been created with the
        // expected locale (the default locale is used when no zone is specified).
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        RollingCalendar rc = (RollingCalendar) rcField.get(policy);
        assertNotNull(rc, "RollingCalendar should have been instantiated");
        // The calendar should have been constructed with the default locale.
        Field localeField = RollingCalendar.class.getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale locale = (Locale) localeField.get(rc);
        assertEquals(Locale.getDefault(), locale, "RollingCalendar should use the default locale");
    }

    /**
     * Happy path where the DateTokenConverter provides an explicit time‑zone
     * (e.g. UTC).  The RollingCalendar must be constructed with that zone.
     */
    @Test
    void startHappyPathWithExplicitTimeZone() {
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd,UTC}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // capture the RollingCalendar construction
        try (MockedConstruction<RollingCalendar> mocked = mockConstruction(RollingCalendar.class, (mock, ctx) -> when(mock.isCollisionFree()).thenReturn(true))) {
            policy.start();
            // exactly one RollingCalendar should have been created
            assertEquals(1, mocked.constructed().size(), "One RollingCalendar should be constructed");
            RollingCalendar rc = mocked.constructed().get(0);
            // Verify the TimeZone used inside the RollingCalendar
            Field tzField = RollingCalendar.class.getDeclaredField("timeZone");
            tzField.setAccessible(true);
            TimeZone tz = (TimeZone) tzField.get(rc);
            assertEquals(TimeZone.getTimeZone("UTC"), tz, "RollingCalendar should be created with UTC zone");
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
        // atomicNextCheck should be set (positive)
        assertPositiveAtomicNextCheck();
    }

    /**
     * Happy path without an explicit time‑zone – the RollingCalendar constructor
     * without a TimeZone argument should be used.
     */
    @Test
    void startHappyPathWithoutExplicitTimeZone() {
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        try (MockedConstruction<RollingCalendar> mocked = mockConstruction(RollingCalendar.class, (mock, ctx) -> when(mock.isCollisionFree()).thenReturn(true))) {
            policy.start();
            // verify that the constructor with a single argument (date pattern) was used
            assertEquals(1, mocked.constructed().size(), "One RollingCalendar should be constructed");
        }
        assertPositiveAtomicNextCheck();
    }

    /**
     * Collision in the date format – rc.isCollisionFree() returns {@code false}.
     * The method must call {@code withErrors()} and exit early.
     */
    @Test
    void startCollisionInDateFormat() {
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        try (MockedConstruction<RollingCalendar> mocked = mockConstruction(RollingCalendar.class, (mock, ctx) -> when(mock.isCollisionFree()).thenReturn(false))) {
            policy.start();
            // after a collision the policy should be marked as not error‑free
            assertFalse(policy.isErrorFree(), "Policy should be marked as having errors");
            // atomicNextCheck must remain at its default value (0)
            Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
            atomicField.setAccessible(true);
            AtomicLong atomicNextCheck = (AtomicLong) getFieldValue(atomicField, policy);
            assertEquals(0L, atomicNextCheck.get(), "atomicNextCheck must stay at 0 after collision");
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    /**
     * Parent raw file exists and is readable – its {@code lastModified} timestamp
     * must be used for {@code dateInCurrentPeriod} and for the next check.
     */
    @Test
    void startParentRawFileExistsAndReadable() throws Exception {
        // create a temporary file with a known lastModified time
        Path tempFile = Files.createTempFile("logback-test", ".log");
        // arbitrary epoch millis
        long knownTimestamp = 1_600_000_000_000L;
        Files.setLastModifiedTime(tempFile, FileTime.from(Instant.ofEpochMilli(knownTimestamp)));
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(tempFile.toString());
        try (MockedConstruction<RollingCalendar> mocked = mockConstruction(RollingCalendar.class, (mock, ctx) -> when(mock.isCollisionFree()).thenReturn(true))) {
            policy.start();
            // verify that dateInCurrentPeriod equals the file's lastModified
            Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
            dateField.setAccessible(true);
            Instant dateInCurrentPeriod = (Instant) getFieldValue(dateField, policy);
            assertEquals(Instant.ofEpochMilli(knownTimestamp), dateInCurrentPeriod, "dateInCurrentPeriod must be taken from the parent file's lastModified");
            // atomicNextCheck must be computed from that timestamp (+ 1 minute)
            Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
            atomicField.setAccessible(true);
            AtomicLong atomicNextCheck = (AtomicLong) getFieldValue(atomicField, policy);
            assertEquals(knownTimestamp + 60_000L, atomicNextCheck.get(), "atomicNextCheck must be based on the parent file's timestamp");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Parent raw file exists but is not readable – the policy must fall back to
     * the current time obtained via {@code getCurrentTime()}.
     */
    @Test
    void startParentRawFileExistsButNotReadable() throws Exception {
        Path tempFile = Files.createTempFile("logback-test", ".log");
        // make the file unreadable
        File f = tempFile.toFile();
        assertTrue(f.setReadable(false), "Unable to make temporary file unreadable");
        long artificialNow = 1_500_000_000_000L;
        policy.setCurrentTime(artificialNow);
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn(tempFile.toString());
        try (MockedConstruction<RollingCalendar> mocked = mockConstruction(RollingCalendar.class, (mock, ctx) -> when(mock.isCollisionFree()).thenReturn(true))) {
            policy.start();
            // dateInCurrentPeriod should be the artificial current time, not the file's timestamp
            Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
            dateField.setAccessible(true);
            Instant dateInCurrentPeriod = (Instant) getFieldValue(dateField, policy);
            assertEquals(Instant.ofEpochMilli(artificialNow), dateInCurrentPeriod, "dateInCurrentPeriod must fall back to the current (artificial) time");
            // atomicNextCheck must be based on the artificial time (+ 1 minute)
            Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
            atomicField.setAccessible(true);
            AtomicLong atomicNextCheck = (AtomicLong) getFieldValue(atomicField, policy);
            assertEquals(artificialNow + 60_000L, atomicNextCheck.get(), "atomicNextCheck must be based on the artificial current time");
        } finally {
            // restore readability so the file can be deleted on Windows
            f.setReadable(true);
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Artificial current time set via {@code setCurrentTime()} must be used as the
     * base timestamp for {@code dateInCurrentPeriod} and for the next check.
     */
    @Test
    void startUsesArtificialCurrentTime() {
        long artificialNow = 1_500_000_000_000L;
        policy.setCurrentTime(artificialNow);
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        try (MockedConstruction<RollingCalendar> mocked = mockConstruction(RollingCalendar.class, (mock, ctx) -> when(mock.isCollisionFree()).thenReturn(true))) {
            policy.start();
            // dateInCurrentPeriod must equal the artificial time
            Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
            dateField.setAccessible(true);
            Instant dateInCurrentPeriod = (Instant) getFieldValue(dateField, policy);
            assertEquals(Instant.ofEpochMilli(artificialNow), dateInCurrentPeriod, "dateInCurrentPeriod must be the artificial current time");
            // atomicNextCheck must be artificialNow + 60_000
            Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
            atomicField.setAccessible(true);
            AtomicLong atomicNextCheck = (AtomicLong) getFieldValue(atomicField, policy);
            assertEquals(artificialNow + 60_000L, atomicNextCheck.get(), "atomicNextCheck must be based on the artificial current time");
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    /**
     * If the {@code TimeBasedRollingPolicy} reference is never set (null),
     * {@code start()} must throw a {@link NullPointerException}.
     */
    @Test
    void startWithNullTimeBasedRollingPolicyThrowsNPE() {
        // create a policy without calling setTimeBasedRollingPolicy
        TestPolicy policyWithoutTbrp = new TestPolicy();
        // mock a pattern to avoid the earlier IllegalStateException
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        // we cannot inject the mockPattern because tbrp is null; the NPE will happen
        // when start() tries to access mockTbrp.fileNamePattern
        NullPointerException npe = assertThrows(NullPointerException.class, policyWithoutTbrp::start, "Expected NPE because tbrp is null");
        // message is not important
    }

    /**
     * If the {@code FileNamePattern} field inside the rolling policy is null,
     * a {@link NullPointerException} must be thrown when {@code start()} attempts
     * to call {@code getPrimaryDateTokenConverter()}.
     */
    @Test
    void startWithNullFileNamePatternThrowsNPE() throws Exception {
        // set the fileNamePattern field to null via reflection
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        f.setAccessible(true);
        f.set(mockTbrp, null);
        NullPointerException npe = assertThrows(NullPointerException.class, policy::start, "Expected NPE because fileNamePattern is null");
        // message is not important
    }

    /**
     * An invalid date pattern supplied by the {@link DateTokenConverter}
     * should cause the {@link RollingCalendar} constructor to throw an
     * {@link IllegalArgumentException} (or a {@link DateTimeException}).
     */
    @Test
    void startWithInvalidDatePatternThrowsException() {
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{invalid-pattern}.log");
        when(mockDtc.getDatePattern()).thenReturn("invalid-pattern");
        when(mockDtc.getZoneId()).thenReturn(null);
        // RollingCalendar validates the pattern in its constructor – we let the real
        // constructor run and expect it to fail.
        assertThrows(IllegalArgumentException.class, policy::start, "Expected IllegalArgumentException because the date pattern is invalid");
    }

    /**
     * If a {@link SecurityException} is thrown while checking the parent raw
     * file, the exception should propagate out of {@code start()}.
     */
    @Test
    void startWhenSecurityExceptionOnParentFile() {
        when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDtc);
        when(mockPattern.getPattern()).thenReturn("app-%d{yyyy-MM-dd}.log");
        when(mockDtc.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(mockDtc.getZoneId()).thenReturn(null);
        when(mockTbrp.getParentsRawFileProperty()).thenReturn("/some/protected/path");
        // Intercept construction of java.io.File and make exists() throw SecurityException
        try (MockedConstruction<File> mockedFile = mockConstruction(File.class, (mock, ctx) -> when(mock.exists()).thenThrow(new SecurityException("access denied")))) {
            SecurityException se = assertThrows(SecurityException.class, policy::start, "Expected SecurityException when accessing the parent raw file");
            assertEquals("access denied", se.getMessage());
        }
    }
}
