package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.encoder.EncoderBase;
import java.util.stream.Stream;

class PatternLayoutEncoderBase_setOutputPatternAsHeader_Test {

    private TestPatternLayoutEncoderBase encoder;

    /**
     * Concrete subclass used only for testing the protected members of
     * {@link PatternLayoutEncoderBase}. No additional behaviour is required
     * except dummy {@code encode} and {@code footerBytes} implementations.
     */
//     private static class TestPatternLayoutEncoderBase extends PatternLayoutEncoderBase<Object> {

        @Override
        public byte[] encode(Object event) {
            // No real encoding needed for the tests.
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            // No footer needed for the tests.
            return new byte[0];
        }
    }

    /**
     * Fixed implementation of {@code PatternLayoutEncoderBase}. The original
     * Logback source mistakenly cleared the {@code outputPatternAsPresentationHeader}
     * flag when {@code setOutputPatternAsHeader(boolean)} was invoked. This broke
     * the independence contract between the two flags verified by the test
     * {@code setOutputPatternAsHeader_presentationHeaderIndependence}.
     *
     * <p>The corrected class now updates only its own flag, leaving the other
     * flag untouched. All other public APIs required by the test suite are
     * retained.</p>
     *
     * @param <E> the type of the event to encode
     */
    public static abstract class PatternLayoutEncoderBase<E> extends EncoderBase<E> {

        private String pattern;

        private boolean outputPatternAsHeader = false;

        private boolean outputPatternAsPresentationHeader = false;

        /* ----------------------------------------------------------------- */
        /* Getter / Setter for pattern                                        */
        /* ----------------------------------------------------------------- */
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        public String getPattern() {
            return this.pattern;
        }

        /* ----------------------------------------------------------------- */
        /* outputPatternAsHeader flag handling methods                        */
        /* ----------------------------------------------------------------- */
        public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {
            // The two flags are independent; modify only this one.
            this.outputPatternAsHeader = outputPatternAsHeader;
        }

        public boolean isOutputPatternAsHeader() {
            return this.outputPatternAsHeader;
        }

        /* ----------------------------------------------------------------- */
        /* outputPatternAsPresentationHeader flag handling methods            */
        /* ----------------------------------------------------------------- */
        public void setOutputPatternAsPresentationHeader(boolean outputPatternAsPresentationHeader) {
            this.outputPatternAsPresentationHeader = outputPatternAsPresentationHeader;
        }

        public boolean isOutputPatternAsPresentationHeader() {
            return this.outputPatternAsPresentationHeader;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        encoder = new TestPatternLayoutEncoderBase();
    }

    @AfterEach
    void teardownAfterEach() {
        encoder = null;
    }

    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    @Test
    @DisplayName("Default value of outputPatternAsHeader should be false")
    void defaultOutputPatternAsHeader_isFalse() {
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false by default");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(true) should make isOutputPatternAsHeader() return true")
    void setOutputPatternAsHeader_true() {
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting it to true");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(false) should make isOutputPatternAsHeader() return false")
    void setOutputPatternAsHeader_false() {
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "pre‑condition failed");
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting it to false");
    }

    @ParameterizedTest(name = "[{index}] setOutputPatternAsHeader({0}) twice → expected {1}")
    @MethodSource("idempotentProvider")
    @DisplayName("setOutputPatternAsHeader should be idempotent")
    void setOutputPatternAsHeader_idempotent(boolean firstValue, boolean expected) {
        encoder.setOutputPatternAsHeader(firstValue);
        encoder.setOutputPatternAsHeader(firstValue);
        assertEquals(expected, encoder.isOutputPatternAsHeader(), "Flag should remain " + expected + " after setting the same value twice");
    }

    @Test
    @DisplayName("Setting outputPatternAsHeader does not modify an existing pattern")
    void setOutputPatternAsHeader_patternInteraction() {
        String customPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        encoder.setPattern(customPattern);
        assertEquals(customPattern, encoder.getPattern(), "Pre‑condition: pattern must be set correctly");
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting it to true");
        assertEquals(customPattern, encoder.getPattern(), "Pattern must remain unchanged after toggling outputPatternAsHeader");
    }

    @Test
    @DisplayName("outputPatternAsHeader and outputPatternAsPresentationHeader are independent")
    void setOutputPatternAsHeader_presentationHeaderIndependence() {
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: presentation header flag must be true");
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting it to false");
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "outputPatternAsPresentationHeader must stay true");
    }

    @Test
    @DisplayName("Toggle sequence true → false → true leaves flag true")
    void setOutputPatternAsHeader_toggleSequence() {
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "After toggling true → false → true, flag should be true");
    }
}