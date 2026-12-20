package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Instant;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_Test {

    // shared objects for all tests
    private static Context context;

    private static RollingFileAppender<Object> rfa;

    private static TimeBasedRollingPolicy<Object> tbrp;

    private static DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh set of objects for each test to avoid cross‑test interference
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // wire the objects together – this mirrors the configuration performed in the
        // original Logback test suite
        rfa.setContext(context);
        tbrp.setContext(context);
        fnatp.setContext(context);
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the policy to release any resources (not strictly required for this test)
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
    }

    /**
     * Injects a mocked {@link TimeBasedRollingPolicy} into the FNATP instance.
     */
    private void injectMockedTbrp(TimeBasedRollingPolicy<Object> mockTbrp) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        f.setAccessible(true);
        f.set(fnatp, mockTbrp);
    }

    /**
     * Injects a mocked {@link FileNamePattern} into the supplied {@link TimeBasedRollingPolicy}.
     */
    private void injectMockedPattern(TimeBasedRollingPolicy<Object> policy, FileNamePattern mockPattern) throws Exception {
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        f.setAccessible(true);
        f.set(policy, mockPattern);
    }

    /**
     * Sets the internal {@code dateInCurrentPeriod} field to the supplied {@link Instant}.
     */
    private void setDateInCurrentPeriod(Instant instant)throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
        f.setAccessible(true);
        f.set(fnatp, instant);
    }

    /**
     * Verifies that {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}
     * returns the correctly formatted file name (without the compression suffix) for the current period.
     */
    @Test
    void shouldReturnFileNameWithoutCompressionSuffixForCurrentPeriod() {
        // given – a known timestamp (Tuesday December 20th 17:59:01 CET 2011)
        // corresponds to 2011‑12‑20
        long startTime = 1324400341553L;
        // pattern includes a compression suffix (.gz); the method under test must strip it
        tbrp.setFileNamePattern("foo-%d{yyyy-MM-dd}.log.gz");
        // initialise the current time inside the naming policy
        fnatp.setCurrentTime(startTime);
        // start the rolling policy hierarchy – this will initialise internal state
        // starts the TimeBasedRollingPolicy
        tbrp.start();
        // starts the DefaultTimeBasedFileNamingAndTriggeringPolicy
        fnatp.start();
        // when – we ask for the file name for the *current* period, without compression suffix
        String actual = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // then – the result must match the expected pattern without the ".gz" part
        assertEquals("foo-2011-12-20.log", actual, "The file name without compression suffix should be derived from the current period");
    }

    /**
     * Normal execution – the converter returns a proper file name.
     */
    @Test
    @DisplayName("Normal execution: converter returns expected file name")
    void normalExecution_returnsFormattedFileName() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        injectMockedTbrp(mockTbrp);
        injectMockedPattern(mockTbrp, mockPattern);
        // a deterministic date: 2023‑08‑15 (no nanoseconds)
        Instant instant = Instant.parse("2023-08-15T00:00:00Z");
        setDateInCurrentPeriod(instant);
        // stub the converter – it receives the Instant and returns the expected string
        when(mockPattern.convert(instant)).thenReturn("logs/app-2023-08-15.log");
        // WHEN
        String actual = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // THEN
        assertEquals("logs/app-2023-08-15.log", actual);
        verify(mockPattern, times(1)).convert(instant);
    }

    /**
     * {@code dateInCurrentPeriod} is {@code null}. The method should throw a NPE because the
     * underlying converter receives a {@code null} argument.
     */
    @Test
    @DisplayName("dateInCurrentPeriod is null → NullPointerException")
    void nullDateInCurrentPeriod_throwsNPE() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        assertDoesNotThrow(() -> {
            injectMockedTbrp(mockTbrp);
            injectMockedPattern(mockTbrp, mockPattern);
        });
        // dateInCurrentPeriod stays null – we do NOT call setDateInCurrentPeriod
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Calling the method with a null date should result in NPE");
    }

    /**
     * {@code tbrp} is not set (remains {@code null}). Accessing
     * {@code tbrp.fileNamePatternWithoutCompSuffix} must cause a NPE.
     */
    @Test
    @DisplayName("tbrp is null → NullPointerException")
    void nullTbrp_throwsNPE()throws Exception {
        // GIVEN – explicitly set the protected field to null
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        f.setAccessible(true);
        f.set(fnatp, null);
        // Set a valid date so that the only failure source is the missing tbrp
        setDateInCurrentPeriod(Instant.now());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "When tbrp is null, a NPE should be thrown");
    }

    /**
     * {@code fileNamePatternWithoutCompSuffix} inside the policy is {@code null}.
     * The method should throw a NPE when trying to invoke {@code convert(...)}.
     */
    @Test
    @DisplayName("fileNamePatternWithoutCompSuffix is null → NullPointerException")
    void nullFileNamePattern_throwsNPE() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        injectMockedTbrp(mockTbrp);
        // deliberately do NOT set a pattern (it stays null)
        Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        f.setAccessible(true);
        f.set(mockTbrp, null);
        setDateInCurrentPeriod(Instant.now());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "When the converter is null, a NPE should be thrown");
    }

    /**
     * Converter returns {@code null}. The focal method must propagate the {@code null}
     * result without throwing.
     */
    @Test
    @DisplayName("Converter returns null → method returns null")
    void converterReturnsNull_propagatesNull() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        injectMockedTbrp(mockTbrp);
        injectMockedPattern(mockTbrp, mockPattern);
        Instant instant = Instant.parse("2023-08-15T00:00:00Z");
        setDateInCurrentPeriod(instant);
        when(mockPattern.convert(instant)).thenReturn(null);
        // WHEN
        String result = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // THEN
        assertNull(result, "The method should return null when the converter returns null");
        verify(mockPattern, times(1)).convert(instant);
    }

    /**
     * Converter throws {@link IllegalArgumentException}. The exception must propagate.
     */
    @Test
    @DisplayName("Converter throws IllegalArgumentException → exception propagates")
    void converterThrowsIllegalArgumentException_propagates() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        injectMockedTbrp(mockTbrp);
        injectMockedPattern(mockTbrp, mockPattern);
        Instant instant = Instant.now();
        setDateInCurrentPeriod(instant);
        when(mockPattern.convert(instant)).thenThrow(new IllegalArgumentException("bad date"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "IllegalArgumentException should be propagated");
        assertEquals("bad date", ex.getMessage());
    }

    /**
     * Converter throws a generic {@link RuntimeException}. The exception must propagate.
     */
    @Test
    @DisplayName("Converter throws RuntimeException → exception propagates")
    void converterThrowsRuntimeException_propagates() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        injectMockedTbrp(mockTbrp);
        injectMockedPattern(mockTbrp, mockPattern);
        Instant instant = Instant.now();
        setDateInCurrentPeriod(instant);
        when(mockPattern.convert(instant)).thenThrow(new RuntimeException("unexpected error"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "RuntimeException should be propagated");
        assertEquals("unexpected error", ex.getMessage());
    }

    /**
     * Converter throws {@link ClassCastException} because it expects a {@link java.util.Date}
     * but receives an {@link Instant}. The exception must propagate.
     */
    @Test
    @DisplayName("Converter throws ClassCastException → exception propagates")
    void converterThrowsClassCastException_propagates() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        injectMockedTbrp(mockTbrp);
        injectMockedPattern(mockTbrp, mockPattern);
        Instant instant = Instant.now();
        setDateInCurrentPeriod(instant);
        when(mockPattern.convert(any())).thenAnswer(invocation -> {
            // Simulate a bad cast inside the converter
            Object arg = invocation.getArgument(0);
            // will throw ClassCastException
            java.util.Date d = (java.util.Date) arg;
            // never reached
            return d.toString();
        });
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "ClassCastException should be propagated");
    }

    /**
     * A proxy implementation of {@code FileNamePattern} that returns {@code null} on the first
     * call and then attempts to invoke a method on that {@code null}, causing a
     * {@link NullPointerException}. The focal method invokes {@code convert} only once,
     * therefore the NPE originates from the proxy itself.
     */
    @Test
    @DisplayName("Proxy converter returns null then NPE → NullPointerException")
    void proxyConverterReturnsNullThenThrowsNPE() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        FileNamePattern proxyPattern = mock(FileNamePattern.class);
        injectMockedTbrp(mockTbrp);
        injectMockedPattern(mockTbrp, proxyPattern);
        Instant instant = Instant.now();
        setDateInCurrentPeriod(instant);
        // First call returns null; subsequent internal call (simulated) throws NPE
        when(proxyPattern.convert(instant)).thenAnswer(invocation -> {
            String result = null;
            // this line throws NPE
            result.length();
            return result;
        });
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "NPE should be thrown from within the proxy converter");
    }
}