package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_Test {

    /**
     * Instance under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    /**
     * Mocked layout – used to verify that setting a layout does not affect the flag.
     */
    @Mock
    private Layout<Object> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test case.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        encoder = null;
    }

    private static Stream<Arguments> repeatedSetProvider() {
        return Stream.of(// presentation setter, true -> true
        Arguments.of(true, true, true), // presentation setter, false -> false
        Arguments.of(true, false, false), // header setter, true -> true
        Arguments.of(false, true, true), // header setter, false -> false
        Arguments.of(false, false, false));
    }

    @Test
    @DisplayName("Default outputPatternAsHeader should be false")
    void defaultOutputPatternAsHeaderIsFalse() {
        // given – encoder is freshly constructed (handled in @BeforeEach)
        // when
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertFalse(result, "When a PatternLayoutEncoderBase is created, outputPatternAsHeader should default to false.");
    }

    @Test
    @DisplayName("Setter setOutputPatternAsPresentationHeader updates the flag")
    void setterUpdatesOutputPatternAsHeader() {
        // given
        encoder.setOutputPatternAsPresentationHeader(true);
        // when
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertTrue(result, "After calling setOutputPatternAsPresentationHeader(true), the getter should return true.");
    }

    @Test
    @DisplayName("Setter setOutputPatternAsPresentationHeader can reset the flag to false")
    void setterCanResetFlagToFalse() {
        // given
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: flag should be true after first set.");
        // when
        encoder.setOutputPatternAsPresentationHeader(false);
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertFalse(result, "After calling setOutputPatternAsPresentationHeader(false), the getter should return false.");
    }

    @Test
    @DisplayName("Setter setOutputPatternAsHeader updates the presentation header flag")
    void setOutputPatternAsHeaderUpdatesFlag() {
        // when
        encoder.setOutputPatternAsHeader(true);
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertTrue(result, "Calling setOutputPatternAsHeader(true) should make isOutputPatternAsPresentationHeader() return true.");
    }

    @Test
    @DisplayName("Setter setOutputPatternAsHeader can reset the flag to false")
    void setOutputPatternAsHeaderCanResetFlag() {
        // given
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: flag should be true after setting header true.");
        // when
        encoder.setOutputPatternAsHeader(false);
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertFalse(result, "Calling setOutputPatternAsHeader(false) should make the flag false.");
    }

    @Test
    @DisplayName("Toggle sequence: presentation true then header false results in false")
    void togglePresentationTrueThenHeaderFalse() {
        // given
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Pre‑condition: flag should be true after presentation true.");
        // when
        encoder.setOutputPatternAsHeader(false);
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertFalse(result, "After setting false via setOutputPatternAsHeader, the final flag should be false.");
    }

    @ParameterizedTest(name = "{index} => first={0}, second={1}, expected={2}")
    @MethodSource("repeatedSetProvider")
    @DisplayName("Repeated set to same value via both setters")
    void repeatedSetSameValue(boolean usePresentationSetter, boolean value, boolean expected) {
        // given
        if (usePresentationSetter) {
            encoder.setOutputPatternAsPresentationHeader(value);
            encoder.setOutputPatternAsPresentationHeader(value);
        } else {
            encoder.setOutputPatternAsHeader(value);
            encoder.setOutputPatternAsHeader(value);
        }
        // when
        boolean result = encoder.isOutputPatternAsPresentationHeader();
        // then
        assertEquals(expected, result, "Repeatedly setting the same value should keep the flag at that value.");
    }

    @Test
    @DisplayName("Mixed order toggling: header true then presentation true stays true")
    void mixedOrderHeaderTrueThenPresentationTrue() {
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Flag should stay true after setting true via both setters.");
    }

    @Test
    @DisplayName("Mixed order toggling: presentation true then header false results in false")
    void mixedOrderPresentationTrueThenHeaderFalse() {
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Flag should be false after setting false via setOutputPatternAsHeader.");
    }

    @Test
    @DisplayName("Mixed order toggling: header false then presentation true results in true")
    void mixedOrderHeaderFalseThenPresentationTrue() {
        encoder.setOutputPatternAsHeader(false);
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Flag should be true after setting true via setOutputPatternAsPresentationHeader.");
    }

    @Test
    @DisplayName("Multiple sequential toggles end with false")
    void multipleSequentialToggles() {
        // sequence: true (presentation), false (presentation), true (header), false (header)
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setOutputPatternAsPresentationHeader(false);
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Final flag should be false after the described toggle sequence.");
    }

    @Test
    @DisplayName("Setting pattern does not affect header flag (default false)")
    void setPatternDoesNotAffectFlagDefault() {
        encoder.setPattern("%msg");
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Calling setPattern should not change the default flag value.");
    }

    @Test
    @DisplayName("Setting pattern after flag true keeps flag true")
    void setPatternAfterFlagTrueKeepsFlag() {
        encoder.setOutputPatternAsHeader(true);
        encoder.setPattern("%d %msg");
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Calling setPattern after flag is true must keep the flag true.");
    }

    @Test
    @DisplayName("Setting layout does not affect header flag (default false)")
    void setLayoutDoesNotAffectFlagDefault() {
        encoder.setLayout(mockLayout);
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Calling setLayout on a fresh encoder should keep the flag false.");
    }

    @Test
    @DisplayName("Setting layout after flag true keeps flag true")
    void setLayoutAfterFlagTrueKeepsFlag() {
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.setLayout(mockLayout);
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Calling setLayout after flag is true must keep the flag true.");
    }

    @Test
    @DisplayName("Calling setPattern(null) does not throw and leaves flag unchanged (default false)")
    void setPatternNullLeavesFlagUnchanged() {
        assertDoesNotThrow(() -> encoder.setPattern(null), "setPattern(null) should not throw an exception.");
        assertFalse(encoder.isOutputPatternAsPresentationHeader(), "Flag should remain false after setPattern(null).");
    }

    @Test
    @DisplayName("Calling setPattern(null) after flag true leaves flag true")
    void setPatternNullAfterFlagTrue() {
        encoder.setOutputPatternAsHeader(true);
        assertDoesNotThrow(() -> encoder.setPattern(null), "setPattern(null) should not throw even when flag is true.");
        assertTrue(encoder.isOutputPatternAsPresentationHeader(), "Flag should remain true after setPattern(null).");
    }
}