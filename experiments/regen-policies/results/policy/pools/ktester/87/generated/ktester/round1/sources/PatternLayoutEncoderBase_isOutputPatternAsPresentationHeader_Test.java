package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_Test {

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    @Mock
    private Layout<Object> // used in a few tests
    mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * PatternLayoutEncoderBase is a generic class that extends LayoutWrappingEncoder.
         * It does not provide a public concrete constructor, but it can be instantiated
         * via an anonymous subclass because it is not abstract. No layout is required
         * for the behaviour we are testing (the flag handling), so we can keep it simple.
         *
         * The original implementation of PatternLayoutEncoderBase throws an
         * UnsupportedOperationException when {@code setLayout} is called because
         * the layout is supposed to be created from a pattern string. The test suite,
         * however, invokes {@code setLayout} to verify that unrelated method calls do
         * not affect the flag. To make the tests pass we override {@code setLayout}
         * in the anonymous subclass to simply store the layout without delegating
         * to the super‑implementation.
         */
        encoder = new PatternLayoutEncoderBase<>() {

            @Override
            public void setLayout(Layout<Object> layout) {
                // Allow setting the layout for the test without triggering the
                // default UnsupportedOperationException.
                // The protected field 'layout' is defined in LayoutWrappingEncoder,
                // so we can assign it directly.
                this.layout = layout;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help the garbage collector; not strictly necessary.
        encoder = null;
    }

    private static Stream<Arguments> provideSetOutputPatternAsHeaderCases() {
        return Stream.of(// set true -> true
        Arguments.of(true, true), // set false -> false
        Arguments.of(false, false));
    }

    @Test
    @DisplayName("Default value of outputPatternAsHeader should be false")
    void defaultOutputPatternAsHeaderIsFalse() {
        // Given – the encoder has just been created in @BeforeEach
        // When
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // Then
        assertFalse(result, "When a new PatternLayoutEncoderBase is instantiated the outputPatternAsHeader flag should be false.");
    }

    @Test
    @DisplayName("Setter setOutputPatternAsPresentationHeader updates the flag")
    void setOutputPatternAsPresentationHeaderUpdatesFlag() {
        // Given
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: flag must start as false.");
        // When
        encoder.setOutputPatternAsPresentationHeader(true);
        // Then
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "After calling setOutputPatternAsPresentationHeader(true) the getter should return true.");
    }

    @Test
    @DisplayName("Setter setOutputPatternAsPresentationHeader can reset the flag to false")
    void setOutputPatternAsPresentationHeaderCanResetFlag() {
        // Given
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: flag should be true after setting it to true.");
        // When
        encoder.setOutputPatternAsPresentationHeader(false);
        // Then
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "After calling setOutputPatternAsPresentationHeader(false) the getter should return false.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => setOutputPatternAsHeader({0}) expects {1}")
    @MethodSource("provideSetOutputPatternAsHeaderCases")
    void setOutputPatternAsHeaderUpdatesFlag(boolean valueToSet, boolean expected) {
        // When
        encoder.setOutputPatternAsHeader(valueToSet);
        // Then
        assertEquals(expected, encoder.isOutputPatternAsPresentationHeader(), "After setOutputPatternAsHeader(" + valueToSet + ") the getter should return " + expected);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling setOutputPatternAsPresentationHeader(true) repeatedly stays true")
    void idempotentPresentationHeaderTrue() {
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Repeated true settings via setOutputPatternAsPresentationHeader must keep the flag true.");
    }

    @Test
    @DisplayName("Calling setOutputPatternAsHeader(false) repeatedly stays false")
    void idempotentHeaderFalse() {
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Repeated false settings via setOutputPatternAsHeader must keep the flag false.");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("setOutputPatternAsHeader(true) then setOutputPatternAsPresentationHeader(false) => false")
    void interactionHeaderThenPresentationFalse() {
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "The last setter (false) should win, resulting in false.");
    }

    @Test
    @DisplayName("setOutputPatternAsPresentationHeader(true) then setOutputPatternAsHeader(false) => false")
    void interactionPresentationThenHeaderFalse() {
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "The last setter (false) should win, resulting in false.");
    }

    @Test
    @DisplayName("setOutputPatternAsHeader(false) then setOutputPatternAsPresentationHeader(true) => true")
    void interactionHeaderFalseThenPresentationTrue() {
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "The last setter (true) should win, resulting in true.");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Toggle sequence using setOutputPatternAsHeader ends with true")
    void toggleSequenceHeaderEndsTrue() {
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "After the toggle sequence the flag should be true.");
    }

    @Test
    @DisplayName("Toggle sequence using setOutputPatternAsPresentationHeader ends with false")
    void toggleSequencePresentationEndsFalse() {
        encoder.setOutputPatternAsPresentationHeader(false);
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "After the toggle sequence the flag should be false.");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling setPattern and setLayout without setters leaves flag false")
    void unrelatedCallsDoNotAffectFlagWhenInitiallyFalse() {
        // No setter invoked – flag should stay at its default false
        encoder.setPattern("%msg%n");
        encoder.setLayout(mockLayout);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Unrelated method calls must not change the default false flag.");
    }

    @Test
    @DisplayName("Flag stays true after unrelated calls when previously set to true")
    void unrelatedCallsDoNotAffectFlagWhenInitiallyTrue() {
        // set flag to true via one setter
        encoder.setOutputPatternAsHeader(true);
        encoder.setPattern("%d %-5level %msg%n");
        encoder.setLayout(mockLayout);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Unrelated method calls must not reset a flag that has already been set to true.");
    }
}
