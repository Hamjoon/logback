package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class PatternLayoutEncoderBase_setOutputPatternAsHeader_Test {

    private TestPatternLayoutEncoderBase encoder;

    /**
     * Concrete subclass used only for testing the protected members of
     * {@link PatternLayoutEncoderBase}. No additional behaviour is required.
     */
    private static class TestPatternLayoutEncoderBase extends PatternLayoutEncoderBase<Object> {
        // No extra implementation needed for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test.
        encoder = new TestPatternLayoutEncoderBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        encoder = null;
    }

    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    @Test
    @DisplayName("Default value of outputPatternAsHeader should be false")
    void defaultOutputPatternAsHeader_isFalse() {
        // given – encoder is freshly created in @BeforeEach
        // when – we query the flag without having set it
        boolean actual = encoder.isOutputPatternAsHeader();
        // then – the default must be false
        assertFalse(actual, "outputPatternAsHeader should be false by default");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(true) should make isOutputPatternAsHeader() return true")
    void setOutputPatternAsHeader_true() {
        // given – encoder with default state (false)
        // when
        encoder.setOutputPatternAsHeader(true);
        boolean actual = encoder.isOutputPatternAsHeader();
        // then
        assertTrue(actual, "outputPatternAsHeader should be true after setting it to true");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(false) should make isOutputPatternAsHeader() return false")
    void setOutputPatternAsHeader_false() {
        // given – encoder where the flag has been set to true first
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "pre‑condition failed");
        // when
        encoder.setOutputPatternAsHeader(false);
        boolean actual = encoder.isOutputPatternAsHeader();
        // then
        assertFalse(actual, "outputPatternAsHeader should be false after setting it to false");
    }

    @ParameterizedTest(name = "[{index}] setOutputPatternAsHeader({0}) twice → expected {1}")
    @MethodSource("idempotentProvider")
    @DisplayName("setOutputPatternAsHeader should be idempotent")
    void setOutputPatternAsHeader_idempotent(boolean firstValue, boolean expected) {
        // first call
        encoder.setOutputPatternAsHeader(firstValue);
        // second call with the same value
        encoder.setOutputPatternAsHeader(firstValue);
        // verify
        assertEquals(expected, encoder.isOutputPatternAsHeader(), "Flag should remain " + expected + " after setting the same value twice");
    }

    @Test
    @DisplayName("Setting outputPatternAsHeader does not modify an existing pattern")
    void setOutputPatternAsHeader_patternInteraction() {
        // given – a custom pattern
        String customPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        encoder.setPattern(customPattern);
        assertEquals(customPattern, encoder.getPattern(), "Pre‑condition: pattern must be set correctly");
        // when – enable header printing
        encoder.setOutputPatternAsHeader(true);
        // then – flag is true and pattern stays the same
        assertTrue(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting it to true");
        assertEquals(customPattern, encoder.getPattern(), "Pattern must remain unchanged after toggling outputPatternAsHeader");
    }

    @Test
    @DisplayName("outputPatternAsHeader and outputPatternAsPresentationHeader are independent")
    void setOutputPatternAsHeader_presentationHeaderIndependence() {
        // given – enable presentation header first
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: presentation header flag must be true");
        // when – explicitly set outputPatternAsHeader to false
        encoder.setOutputPatternAsHeader(false);
        // then – only the header flag changes
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting it to false");
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "outputPatternAsPresentationHeader must stay true");
    }

    @Test
    @DisplayName("Toggle sequence true → false → true leaves flag true")
    void setOutputPatternAsHeader_toggleSequence() {
        // sequence: true, false, true
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "After toggling true → false → true, flag should be true");
    }
}
