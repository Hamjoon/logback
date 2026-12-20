package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsHeader_Test {

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the pattern consistent.
        encoder = null;
    }

    @Test
    @DisplayName("Default value of outputPatternAsHeader should be false")
    void defaultOutputPatternAsHeaderIsFalse() {
        // Given – a newly constructed encoder (handled in @BeforeEach)
        // When
        boolean result = encoder.isOutputPatternAsHeader();
        // Then
        assertFalse(result, "The default value of outputPatternAsHeader must be false");
    }

    @Test
    @DisplayName("Setter should update outputPatternAsHeader to true")
    void setOutputPatternAsHeaderTrue() {
        // Given
        encoder.setOutputPatternAsHeader(true);
        // When
        boolean result = encoder.isOutputPatternAsHeader();
        // Then
        assertTrue(result, "After setting to true, isOutputPatternAsHeader() should return true");
    }

    @Test
    @DisplayName("Setter should update outputPatternAsHeader to false")
    void setOutputPatternAsHeaderFalse() {
        // Given – first set to true to ensure the flag changes
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true");
        // When – set back to false
        encoder.setOutputPatternAsHeader(false);
        boolean result = encoder.isOutputPatternAsHeader();
        // Then
        assertFalse(result, "After setting to false, isOutputPatternAsHeader() should return false");
    }

    @Test
    @DisplayName("Calling setOutputPatternAsHeader(true) then setOutputPatternAsHeader(false) results in false")
    void toggleHeaderFlag() {
        // When
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        boolean result = encoder.isOutputPatternAsHeader();
        // Then
        assertFalse(result, "Final state after true → false sequence must be false");
    }

    @Test
    @DisplayName("setOutputPatternAsPresentationHeader(true) must not affect outputPatternAsHeader")
    void presentationHeaderDoesNotChangeOutputPatternFlag() {
        // When
        encoder.setOutputPatternAsPresentationHeader(true);
        boolean result = encoder.isOutputPatternAsHeader();
        // Then
        assertFalse(result, "Calling setOutputPatternAsPresentationHeader(true) should leave outputPatternAsHeader false");
    }

    @Test
    @DisplayName("outputPatternAsHeader remains true after setOutputPatternAsPresentationHeader(true)")
    void headerFlagRemainsTrueAfterPresentationHeader() {
        // Given
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true before presentation header call");
        // When
        encoder.setOutputPatternAsPresentationHeader(true);
        boolean result = encoder.isOutputPatternAsHeader();
        // Then
        assertTrue(result, "outputPatternAsHeader must stay true after calling setOutputPatternAsPresentationHeader(true)");
    }
}
