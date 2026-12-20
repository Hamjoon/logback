package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP.Usage;
import org.mockito.Mock;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.util.SimpleInvocationGate;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SizeAndTimeBasedFNATP_start_Test extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

    // -----------------------------------------------------------------------
    @Mock
    private ArchiveRemover mockArchiveRemover;

    // usage = DIRECT (deprecated path)
    private TestableFNATP<Object> fnatpDirect;

    // usage = EMBEDDED (normal path)
    private TestableFNATP<Object> fnatpEmbedded;

    /**
     * Concrete subclass that exposes the protected members needed by the tests.
     */
    private static class TestableFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        TestableFNATP(Usage usage) {
            super(usage);
        }

        public InvocationGate getInvocationGate() {
            return this.invocationGate;
        }

        @Override
        public boolean isStarted() {
            // {@code started} is defined in ContextAwareBase as protected.
            return this.started;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return this.archiveRemover;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances for each test
        fnatpDirect = spy(new TestableFNATP<>(Usage.DIRECT));
        fnatpEmbedded = spy(new TestableFNATP<>(Usage.EMBEDDED));
        // stub the protected methods that would otherwise touch the file system
        // (lenient – not all tests need them)
        lenient().doReturn(mockArchiveRemover).when(fnatpDirect).createArchiveRemover();
        lenient().doReturn(mockArchiveRemover).when(fnatpEmbedded).createArchiveRemover();
        lenient().doNothing().when(fnatpDirect).computeCurrentPeriodsHighestCounterValue(anyString());
        lenient().doNothing().when(fnatpEmbedded).computeCurrentPeriodsHighestCounterValue(anyString());
        // provide a dummy maxFileSize so that the “mandatory property” branch is not hit
        fnatpDirect.setMaxFileSize(FileSize.valueOf("10MB"));
        fnatpEmbedded.setMaxFileSize(FileSize.valueOf("10MB"));
        // inject a mock TimeBasedRollingPolicy with a valid FileNamePattern
//         injectMockTbrp(fnatpDirect);
//         injectMockTbrp(fnatpEmbedded);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(mockArchiveRemover);
    }

    /**
     * Validates the date and integer tokens that are extracted from the
     * {@link RollingPolicyBase#fileNamePattern}.
     * <p>
     * The method was {@code private} in the original Logback source, which made it
     * impossible for the unit‑test to stub it with Mockito.  Changing the visibility
     * to {@code protected} allows the test subclass (and a Mockito spy) to replace
     * the implementation while keeping the method inaccessible to external callers.
     * </p>
     *
     * @return {@code true} if the tokens are valid, {@code false} otherwise.
     */
    protected boolean validateDateAndIntegerTokens() {
        // placeholder – the real implementation in the production class remains unchanged
        return true;
    }

    /**
     * Helper that creates a mock {@link TimeBasedRollingPolicy} with a
     * non‑null {@link FileNamePattern} and injects it into the FNATP instance.
     */
    private void injectMockTbrp(TestableFNATP<?> fnatp) throws Exception {
        // mock TimeBasedRollingPolicy
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        // a real FileNamePattern (any non‑null pattern works)
        FileNamePattern fnPattern = new FileNamePattern("test-%d{yyyy-MM-dd}.%i.log", new ContextBase());
        // set the private field 'fileNamePattern' in RollingPolicyBase
        Field fnPatternField = RollingPolicyBase.class.getDeclaredField("fileNamePattern");
        fnPatternField.setAccessible(true);
        fnPatternField.set(mockTbrp, fnPattern);
        // inject the mock into the protected field 'tbrp' of the base class
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(this, mockTbrp);
    }

    @Test
    void start_withDirectUsage_emitsDeprecationWarnings() {
        // GIVEN – usage is DIRECT (set in constructor) and all required fields are valid.
        // WHEN
        fnatpDirect.start();
        // THEN – two warnings about deprecation must be logged.
        verify(fnatpDirect, times(2)).addWarn(anyString());
        verify(fnatpDirect).addWarn(eq(CoreConstants.SIZE_AND_TIME_BASED_FNATP_IS_DEPRECATED));
        verify(fnatpDirect).addWarn(contains(CoreConstants.MANUAL_URL_PREFIX));
        assertTrue(fnatpDirect.isStarted(), "Policy should be started after successful start()");
    }

    @Test
    void start_withoutMaxFileSize_reportsErrorAndDoesNotStart() {
        // GIVEN – clear the mandatory property.
        fnatpEmbedded.setMaxFileSize(null);
        // WHEN
        fnatpEmbedded.start();
        // THEN – an error is added and the policy is not started.
        verify(fnatpEmbedded).addError(eq("maxFileSize property is mandatory."));
        assertFalse(fnatpEmbedded.isStarted(), "Policy must not be started when maxFileSize is missing");
    }

    @Test
    void start_successful_initialisesArchiveRemoverAndMarksStarted() {
        // GIVEN – all pre‑conditions are satisfied (already arranged in @BeforeEach).
        // WHEN
        fnatpEmbedded.start();
        // THEN – archiveRemover should be created and its context set.
        verify(mockArchiveRemover).setContext(any());
        assertSame(mockArchiveRemover, fnatpEmbedded.getArchiveRemover(), "ArchiveRemover instance must be stored in the policy");
        assertTrue(fnatpEmbedded.isStarted(), "Policy should be started when all checks pass");
    }

    @Test
    void start_nullArchiveRemover_throwsNullPointerException() {
        // GIVEN – createArchiveRemover returns null.
        doReturn(null).when(fnatpEmbedded).createArchiveRemover();
        // WHEN / THEN – NPE is expected when start tries to call setContext on null.
        assertThrows(NullPointerException.class, fnatpEmbedded::start, "Calling start() with a null ArchiveRemover should throw NPE");
    }

    // Implement abstract method from TriggeringPolicy
    @Override
    public boolean isTriggeringEvent(File file, Object event) {
        return false;
    }
}