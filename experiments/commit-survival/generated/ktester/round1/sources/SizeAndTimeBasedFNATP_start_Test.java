package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.Instant;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_start_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    TimeBasedRollingPolicy<Object> mockTbrp;

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    ArchiveRemover mockArchiveRemover;

    // the object under test
    SizeAndTimeBasedFNATP<Object> fnatp;

    // spy – we can stub protected methods
    SizeAndTimeBasedFNATP<Object> spyFnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test – using the DIRECT constructor
        fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        // Spy so that we can stub protected/package‑private methods
        spyFnatp = Mockito.spy(fnatp);
        // ---- inject the minimal context required by the super‑class ----
//         setField(spyFnatp, "context", mockContext);
//         setField(spyFnatp, "tbrp", mockTbrp);
//         setField(spyFnatp, "dateInCurrentPeriod", java.util.Date.from(java.time.Instant.now()));
        // ---- set a default, valid FileNamePattern (used by most tests) ----
        FileNamePattern defaultPattern = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.%i.log", mockContext);
//         setField(spyFnatp, "fileNamePattern", defaultPattern);
        // ---- make the protected helpers harmless ----
        // createArchiveRemover() is called in start(); we replace it with a mock
        doReturn(mockArchiveRemover).when(spyFnatp).createArchiveRemover();
        // computeCurrentPeriodsHighestCounterValue(..) does not need to do anything
        doNothing().when(spyFnatp).computeCurrentPeriodsHighestCounterValue(anyString());
        // The super class may call isErrorFree() – by default it returns true,
        // but we ensure the flag is cleared before each test.
//         setField(spyFnatp, "started", false);
    }

    // -----------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // field may be declared in a superclass
            Class<?> cls = target.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(name);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    // -----------------------------------------------------------------------
    private static Object getField(Object target, String name) throws Exception {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // walk super‑classes
            Class<?> cls = target.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(target);
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("DIRECT usage adds deprecation warnings")
    void directUsageAddsDeprecationWarnings() throws Exception {
        // GIVEN – a valid maxFileSize so that start() proceeds past the mandatory check
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("10MB"));
        // WHEN
        spyFnatp.start();
        // THEN – the two deprecation warnings must have been emitted
        InOrder inOrder = inOrder(spyFnatp);
        inOrder.verify(spyFnatp).addWarn(CoreConstants.SIZE_AND_TIME_BASED_FNATP_IS_DEPRECATED);
        inOrder.verify(spyFnatp).addWarn(contains(CoreConstants.MANUAL_URL_PREFIX));
        // also the policy should be marked as started
        assertTrue((boolean) getField(spyFnatp, "started"));
    }

    @Test
    @DisplayName("Missing maxFileSize produces an error and the policy is not started")
    void missingMaxFileSizeProducesError() throws Exception {
        // GIVEN – maxFileSize left null (default)
        setField(spyFnatp, "maxFileSize", null);
        // Use EMBEDDED usage to avoid the deprecation warnings path
        setField(spyFnatp, "usage", SizeAndTimeBasedFNATP.Usage.EMBEDDED);
        // WHEN
        spyFnatp.start();
        // THEN – an error should have been added and the policy must stay stopped
        verify(spyFnatp).addError("maxFileSize property is mandatory.");
        assertFalse((boolean) getField(spyFnatp, "started"));
    }

    @Test
    @DisplayName("When checkIncrement is set, a SimpleInvocationGate with the duration is used")
    void checkIncrementCreatesSimpleInvocationGate() throws Exception {
        // GIVEN – a valid maxFileSize and a non‑null checkIncrement
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("5MB"));
        Duration inc = Duration.buildBySeconds(2);
        setField(spyFnatp, "checkIncrement", inc);
        // WHEN
        spyFnatp.start();
        // THEN – the internal invocationGate must be a SimpleInvocationGate with the same duration
        Object gate = getField(spyFnatp, "invocationGate");
        assertTrue(gate instanceof SimpleInvocationGate, "invocationGate should be an instance of SimpleInvocationGate");
        // verify the gate holds the same duration (SimpleInvocationGate stores it in a private field)
        Duration stored = (Duration) getField(gate, "duration");
        assertEquals(inc, stored, "SimpleInvocationGate must contain the configured Duration");
    }

    @Test
    @DisplayName("Super class error prevents start – no further processing")
    void superErrorPreventsStart() throws Exception {
        // GIVEN – force super.isErrorFree() to return false
        doReturn(false).when(spyFnatp).isErrorFree();
        // also set a valid maxFileSize to isolate the early‑exit behaviour
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("1MB"));
        // WHEN
        spyFnatp.start();
        // THEN – start returns early
        verify(spyFnatp, never()).addError(anyString());
        verify(spyFnatp, never()).addWarn(anyString());
        verify(spyFnatp, never()).createArchiveRemover();
        assertFalse((boolean) getField(spyFnatp, "started"));
    }

    @Test
    @DisplayName("Invalid tokens abort start and mark errors")
    void invalidTokensAbortStart() throws Exception {
        // GIVEN – valid maxFileSize but an invalid pattern (no date/integer tokens)
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("2MB"));
        FileNamePattern invalidPattern = new FileNamePattern("logs/app.log", mockContext);
        setField(spyFnatp, "fileNamePattern", invalidPattern);
        // WHEN
        spyFnatp.start();
        // THEN – withErrors() should be invoked and start should not succeed
        verify(spyFnatp).withErrors();
        verify(spyFnatp, never()).createArchiveRemover();
        assertFalse((boolean) getField(spyFnatp, "started"));
    }

    @Test
    @DisplayName("Successful start sets started flag and invokes helpers")
    void successfulStartSetsStartedTrue() throws Exception {
        // GIVEN – EMBEDDED usage, all required fields set, validation succeeds
        setField(spyFnatp, "usage", SizeAndTimeBasedFNATP.Usage.EMBEDDED);
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("10MB"));
        // fileNamePattern already valid from @BeforeEach
        // WHEN
        spyFnatp.start();
        // THEN – archiveRemover receives the context, computeCurrentPeriodsHighestCounterValue is called,
        // and the policy is marked as started.
        verify(mockArchiveRemover).setContext(mockContext);
        verify(spyFnatp).computeCurrentPeriodsHighestCounterValue(anyString());
        assertTrue((boolean) getField(spyFnatp, "started"));
        // no deprecation warnings for EMBEDDED usage
        verify(spyFnatp, never()).addWarn(anyString());
    }

    @Test
    @DisplayName("Embedded usage does not emit deprecation warnings")
    void embeddedUsageNoDeprecationWarnings() throws Exception {
        setField(spyFnatp, "usage", SizeAndTimeBasedFNATP.Usage.EMBEDDED);
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("8MB"));
        spyFnatp.start();
        verify(spyFnatp, never()).addWarn(anyString());
        assertTrue((boolean) getField(spyFnatp, "started"));
    }

    @Test
    @DisplayName("Direct usage successful start – warnings + normal start flow")
    void directUsageSuccessfulStart() throws Exception {
        // keep usage DIRECT (default)
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("5MB"));
        spyFnatp.start();
        // warnings
        InOrder inOrder = inOrder(spyFnatp);
        inOrder.verify(spyFnatp).addWarn(CoreConstants.SIZE_AND_TIME_BASED_FNATP_IS_DEPRECATED);
        inOrder.verify(spyFnatp).addWarn(contains(CoreConstants.MANUAL_URL_PREFIX));
        // normal start actions
        verify(mockArchiveRemover).setContext(mockContext);
        verify(spyFnatp).computeCurrentPeriodsHighestCounterValue(anyString());
        assertTrue((boolean) getField(spyFnatp, "started"));
    }

    @Test
    @DisplayName("Default invocation gate when checkIncrement is null")
    void defaultInvocationGateWhenCheckIncrementNull() throws Exception {
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("3MB"));
        setField(spyFnatp, "checkIncrement", null);
        spyFnatp.start();
        Object gate = getField(spyFnatp, "invocationGate");
        assertTrue(gate instanceof SimpleInvocationGate);
        // the default SimpleInvocationGate stores a null duration
        Duration stored = (Duration) getField(gate, "duration");
        assertNull(stored, "Default SimpleInvocationGate should have no duration");
    }

    @Test
    @DisplayName("ArchiveRemover receives the policy's context")
    void archiveRemoverReceivesContext() throws Exception {
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("1MB"));
        spyFnatp.start();
        verify(mockArchiveRemover, times(1)).setContext(mockContext);
    }

    @Test
    @DisplayName("computeCurrentPeriodsHighestCounterValue called with correct stem regex")
    void computeCurrentPeriodsHighestCounterValueUsesStemRegex() throws Exception {
        // GIVEN – a deterministic regex from the FileNamePattern
        String regex = "logs/app-2023-03-15.%i.log";
        FileNamePattern realPattern = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.%i.log", mockContext);
        FileNamePattern spyPattern = Mockito.spy(realPattern);
        when(spyPattern.toRegexForFixedDate(any(Instant.class))).thenReturn(regex);
        setField(spyFnatp, "fileNamePattern", spyPattern);
        setField(spyFnatp, "maxFileSize", FileSize.valueOf("4MB"));
        // Capture the argument passed to computeCurrentPeriodsHighestCounterValue
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        doNothing().when(spyFnatp).computeCurrentPeriodsHighestCounterValue(captor.capture());
        // WHEN
        spyFnatp.start();
        // THEN – the stem part after the last '/' should be passed
        String expectedStem = "app-2023-03-15.%i.log";
        assertEquals(expectedStem, captor.getValue(), "Stem regex passed to computeCurrentPeriodsHighestCounterValue is incorrect");
    }

//     @Test
//     @DisplayName("Negative Duration causes IllegalArgumentException from SimpleInvocationGate")
//     void negativeDurationThrowsException() {
//         setField(spyFnatp, "maxFileSize", FileSize.valueOf("10MB"));
//         // negative duration
//         Duration negative = Duration.buildBySeconds(-5);
//         setField(spyFnatp, "checkIncrement", negative);
//         // The constructor of SimpleInvocationGate validates the duration and throws
//         assertThrows(IllegalArgumentException.class, () -> spyFnatp.start(), "A negative Duration should cause IllegalArgumentException");
//     }
}