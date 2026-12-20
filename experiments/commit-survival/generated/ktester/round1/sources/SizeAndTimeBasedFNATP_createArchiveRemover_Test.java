package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_createArchiveRemover_Test {

    private static final String PATTERN = "myLog-%d{yyyy-MM-dd}.%i.log";

    private StubTimeBasedRollingPolicy<Object> stubTbrp;

    @Mock
    private RollingCalendar mockRc;

    private TestableSizeAndTimeBasedFNATP<Object> testInstance;

    private static final String VALID_PATTERN = "log-%d{yyyy-MM-dd}.%i.gz";

    /**
     * Stub implementation of {@link TimeBasedRollingPolicy} exposing the
     * {@code fileNamePattern} field that the production code accesses directly.
     *
     * The test mutates {@code fileNamePattern} (a {@code String}) to simulate
     * various scenarios (null, invalid patterns, etc.).  To make the production
     * code work we override {@link #getFileNamePattern()} so that it returns
     * the current string value.
     */
    private static class StubTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {

        /**
         * The pattern string that the test can modify directly.
         */
        String fileNamePattern;

        StubTimeBasedRollingPolicy(String pattern) {
            this.fileNamePattern = pattern;
        }

        /**
         * Returns the current pattern string.  If the string is {@code null}
         * the production code will treat it as missing.
         */
        @Override
        public String getFileNamePattern() {
            return fileNamePattern;
        }
    }

    /**
     * Concrete subclass that makes the protected {@code createArchiveRemover()}
     * method publicly accessible for the test.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        TestableSizeAndTimeBasedFNATP(TimeBasedRollingPolicy<E> tbrp, RollingCalendar rc) {
            // The fields {@code tbrp} and {@code rc} are protected in the
            // superclass, so we can assign them directly.
            this.tbrp = tbrp;
            this.rc = rc;
        }

        ArchiveRemover invokeCreateArchiveRemover() {
            return super.createArchiveRemover();
        }
    }

    private static class InvalidPatternCase {

        final String pattern;

        final String expectedMessageFragment;

        InvalidPatternCase(String pattern, String expectedMessageFragment) {
            this.pattern = pattern;
            this.expectedMessageFragment = expectedMessageFragment;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the stub policy with a deterministic pattern.
        stubTbrp = new StubTimeBasedRollingPolicy<>(PATTERN);
        // Mockito will initialise {@code mockRc}.
        testInstance = new TestableSizeAndTimeBasedFNATP<>(stubTbrp, mockRc);
        // Re‑initialise with a valid pattern that contains both %d and %i.
        stubTbrp = new StubTimeBasedRollingPolicy<>(VALID_PATTERN);
        testInstance = new TestableSizeAndTimeBasedFNATP<>(stubTbrp, mockRc);
    }

    /* --------------------------------------------------------------
     *  Token validation tests (missing %i, missing %d, both missing, empty)
     * -------------------------------------------------------------- */
    private static Stream<InvalidPatternCase> invalidPatternProvider() {
        return Stream.of(// missing %i
        new InvalidPatternCase("log-%d{yyyy-MM-dd}.gz", SizeAndTimeBasedFNATP.MISSING_INT_TOKEN), // missing %d
        new InvalidPatternCase("log-%i.gz", SizeAndTimeBasedFNATP.MISSING_DATE_TOKEN), // missing both (first missing token reported)
        new InvalidPatternCase("log.gz", SizeAndTimeBasedFNATP.MISSING_INT_TOKEN), // empty pattern
        new InvalidPatternCase("", SizeAndTimeBasedFNATP.MISSING_DATE_TOKEN));
    }

    @Test
    void createArchiveRemover_returnsSizeAndTimeBasedArchiveRemoverWithCorrectParameters() {
        // WHEN
        ArchiveRemover remover = testInstance.invokeCreateArchiveRemover();
        // THEN
        assertNotNull(remover, "createArchiveRemover() must not return null");
        assertTrue(remover instanceof SizeAndTimeBasedArchiveRemover, "Returned remover should be an instance of SizeAndTimeBasedArchiveRemover");
        // Verify that the internal state of the remover matches what we supplied.
        try {
            Field patternField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
            patternField.setAccessible(true);
            String actualPattern = (String) patternField.get(remover);
            assertEquals(PATTERN, actualPattern, "The fileNamePattern inside the remover should match the one supplied to the policy");
            Field rcField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("rc");
            rcField.setAccessible(true);
            RollingCalendar actualRc = (RollingCalendar) rcField.get(remover);
            assertSame(mockRc, actualRc, "The RollingCalendar inside the remover should be the same instance supplied to the policy");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying internal state of SizeAndTimeBasedArchiveRemover", e);
        }
    }

    /* --------------------------------------------------------------
     *  Null pattern handling
     * -------------------------------------------------------------- */
    @Test
    void createArchiveRemover_nullPattern_throwsNullPointerException() {
        // simulate missing pattern
        stubTbrp.fileNamePattern = null;
        assertThrows(NullPointerException.class, () -> testInstance.invokeCreateArchiveRemover(), "When fileNamePattern is null a NullPointerException should propagate");
    }

    /* --------------------------------------------------------------
     *  Null RollingCalendar handling
     * -------------------------------------------------------------- */
    @Test
    void createArchiveRemover_nullRollingCalendar_createsRemoverWithNullContext() {
        // Build a new instance with a null RollingCalendar
        testInstance = new TestableSizeAndTimeBasedFNATP<>(stubTbrp, null);
        ArchiveRemover remover = testInstance.invokeCreateArchiveRemover();
        assertNotNull(remover, "Remover must still be created when rc is null");
        assertTrue(remover instanceof SizeAndTimeBasedArchiveRemover, "Remover type must be SizeAndTimeBasedArchiveRemover");
        // Verify that the internal rc field is null
        try {
            Field rcField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("rc");
            rcField.setAccessible(true);
            Object rcValue = rcField.get(remover);
            assertNull(rcValue, "The rc field inside the remover should be null");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking rc field", e);
        }
    }

    /* --------------------------------------------------------------
     *  Two successive calls must return distinct instances
     * -------------------------------------------------------------- */
    @Test
    void createArchiveRemover_multipleCalls_returnDifferentInstances() {
        ArchiveRemover first = testInstance.invokeCreateArchiveRemover();
        ArchiveRemover second = testInstance.invokeCreateArchiveRemover();
        assertNotSame(first, second, "Each invocation should create a new SizeAndTimeBasedArchiveRemover instance");
    }

    /* --------------------------------------------------------------
     *  Null tbrp field handling
     * -------------------------------------------------------------- */
    @Test
    void createArchiveRemover_nullTbrp_throwsNullPointerException() {
        // directly set protected field to null
        testInstance.tbrp = null;
        assertThrows(NullPointerException.class, () -> testInstance.invokeCreateArchiveRemover(), "If tbrp is null a NullPointerException should be thrown");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @MethodSource("invalidPatternProvider")
    void createArchiveRemover_invalidPatterns_throwIllegalArgumentException(InvalidPatternCase ic) {
        stubTbrp.fileNamePattern = ic.pattern;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> testInstance.invokeCreateArchiveRemover(), "Invalid pattern should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains(ic.expectedMessageFragment), () -> "Exception message should contain token hint: " + ic.expectedMessageFragment);
    }
}
