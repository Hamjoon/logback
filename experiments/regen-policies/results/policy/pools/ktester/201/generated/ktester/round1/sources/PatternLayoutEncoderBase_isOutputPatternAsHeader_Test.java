package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsHeader_Test {

    private PatternLayoutEncoderBase<Object> encoder;

    @Mock
    private Layout<Object> // used in setLayout‑related tests
    mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test method.
        // A raw Layout instance is not required for testing the getter/setter
        // of the outputPatternAsHeader flag.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    @Test
    void defaultOutputPatternAsHeaderShouldBeFalse() {
        // given – encoder is freshly instantiated (handled in @BeforeEach)
        // when
        boolean result = encoder.isOutputPatternAsHeader();
        // then
        assertFalse(result, "The default value of outputPatternAsHeader must be false");
    }

    @Test
    void setOutputPatternAsHeaderShouldToggleFlag() {
        // given – encoder is freshly instantiated
        // when – set to true
        encoder.setOutputPatternAsHeader(true);
        // then
        assertTrue(encoder.isOutputPatternAsHeader(), "After setting to true, isOutputPatternAsHeader() should return true");
        // when – set back to false
        encoder.setOutputPatternAsHeader(false);
        // then
        assertFalse(encoder.isOutputPatternAsHeader(), "After setting to false, isOutputPatternAsHeader() should return false");
    }

    // -----------------------------------------------------------------
    @Test
    void setOutputPatternAsPresentationHeaderShouldToggleFlag() {
        // true case
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "setOutputPatternAsPresentationHeader(true) must set flag to true");
        // false case
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "setOutputPatternAsPresentationHeader(false) must set flag to false");
    }

    // -----------------------------------------------------------------
    @Test
    void mixedSetterCalls_LastCallWins_True() {
        // Sequence: setOutputPatternAsHeader(false) → setOutputPatternAsPresentationHeader(true)
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "After false then true, final flag must be true");
    }

    @Test
    void mixedSetterCalls_LastCallWins_False() {
        // Sequence: setOutputPatternAsPresentationHeader(true) → setOutputPatternAsHeader(false)
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "After true then false, final flag must be false");
    }

    // -----------------------------------------------------------------
    @Test
    void idempotentSetOutputPatternAsHeader_True() {
        encoder.setOutputPatternAsHeader(true);
        // second call should not change state
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsHeader(true) twice must keep flag true");
    }

    @Test
    void idempotentSetOutputPatternAsHeader_False() {
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsHeader(false) twice must keep flag false");
    }

    // -----------------------------------------------------------------
    @Test
    void idempotentSetOutputPatternAsPresentationHeader_True() {
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsPresentationHeader(true) twice must keep flag true");
    }

    @Test
    void idempotentSetOutputPatternAsPresentationHeader_False() {
        encoder.setOutputPatternAsPresentationHeader(false);
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "Calling setOutputPatternAsPresentationHeader(false) twice must keep flag false");
    }

    // -----------------------------------------------------------------
    @Test
    void setPatternDoesNotAffectFlag_True() {
        encoder.setOutputPatternAsHeader(true);
        // pattern change should not touch the flag
        encoder.setPattern("%d %msg");
        assertTrue(encoder.isOutputPatternAsHeader(), "Changing pattern must not modify a true flag");
    }

    @Test
    void setPatternDoesNotAffectFlag_False() {
        encoder.setOutputPatternAsHeader(false);
        encoder.setPattern(null);
        assertFalse(encoder.isOutputPatternAsHeader(), "Changing pattern must not modify a false flag");
    }

    // -----------------------------------------------------------------
    @Test
    void setLayoutDoesNotAffectFlag_True() {
        encoder.setOutputPatternAsPresentationHeader(true);
        // layout change should not affect the flag
        encoder.setLayout(mockLayout);
        assertTrue(encoder.isOutputPatternAsHeader(), "Changing layout must not modify a true flag");
    }

    @Test
    void setLayoutDoesNotAffectFlag_False() {
        encoder.setOutputPatternAsPresentationHeader(false);
        encoder.setLayout(mockLayout);
        assertFalse(encoder.isOutputPatternAsHeader(), "Changing layout must not modify a false flag");
    }

    // -----------------------------------------------------------------
    @Test
    void multipleMixedSetterCalls_FinalTrue() {
        // Sequence: header(true) → presentationHeader(false) → header(true)
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsPresentationHeader(false);
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Final flag after true → false → true must be true");
    }

    @Test
    void multipleMixedSetterCalls_FinalFalse() {
        // Sequence: presentationHeader(true) → header(false) → presentationHeader(false)
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "Final flag after true → false → false must be false");
    }

    // -----------------------------------------------------------------
    @Test
    void repeatedToggling_FinalFalse() {
        // toggle three times with an extra final toggle to false
        // true
        encoder.setOutputPatternAsHeader(true);
        // false
        encoder.setOutputPatternAsHeader(false);
        // true
        encoder.setOutputPatternAsHeader(true);
        // false (final)
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "After the described toggling sequence the final flag must be false");
    }

    @Test
    void repeatedToggling_FinalTrue() {
        // toggle using both setters, ending with true
        // false
        encoder.setOutputPatternAsHeader(false);
        // true
        encoder.setOutputPatternAsPresentationHeader(true);
        // true (no change)
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "After the described mixed toggling sequence the final flag must be true");
    }
}
