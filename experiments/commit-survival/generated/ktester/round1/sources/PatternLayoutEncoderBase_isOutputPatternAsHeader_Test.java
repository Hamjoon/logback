package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_isOutputPatternAsHeader_Test {

    /**
     * The encoder under test – we use {@code String} as the generic type.
     */
    private PatternLayoutEncoderBase<String> encoder;

    /**
     * A mock {@link Layout} required by {@link LayoutWrappingEncoder}.
     */
    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        encoder = new PatternLayoutEncoderBase<>();
        // No layout injection is required for the flag‑related tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the garbage collector and isolates tests.
        encoder = null;
    }

    /**
     * Provides a stream of arguments for the {@code additionalBehaviorTests} method.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a human‑readable description (used as the test name),</li>
     *   <li>a {@link Consumer} that mutates the encoder according to the test case,</li>
     *   <li>the expected boolean result of {@link PatternLayoutEncoderBase#isOutputPatternAsHeader()}.</li>
     * </ul>
     */
    private static Stream<Arguments> additionalBehaviorProvider() {
        return Stream.of(
                Arguments.of(
                        "Toggle the flag: set true then false; expect false",
                        (Consumer<PatternLayoutEncoderBase<String>>) enc -> {
                            enc.setOutputPatternAsHeader(true);
                            enc.setOutputPatternAsHeader(false);
                        },
                        false),

                Arguments.of(
                        "setOutputPatternAsPresentationHeader(true) does not affect outputPatternAsHeader; expect false",
                        (Consumer<PatternLayoutEncoderBase<String>>) enc -> enc.setOutputPatternAsPresentationHeader(true),
                        false),

                Arguments.of(
                        "Configure pattern without touching header; expect false",
                        (Consumer<PatternLayoutEncoderBase<String>>) enc -> enc.setPattern("%msg%n"),
                        false),

                Arguments.of(
                        "Set header true then change presentation header; expect true",
                        (Consumer<PatternLayoutEncoderBase<String>>) enc -> {
                            enc.setOutputPatternAsHeader(true);
                            enc.setOutputPatternAsPresentationHeader(false);
                        },
                        true),

                Arguments.of(
                        "Calling setOutputPatternAsHeader(true) repeatedly; expect true",
                        (Consumer<PatternLayoutEncoderBase<String>>) enc -> {
                            enc.setOutputPatternAsHeader(true);
                            enc.setOutputPatternAsHeader(true);
                        },
                        true)
        );
    }

    @Test
    void givenNewEncoder_whenIsOutputPatternAsHeader_thenReturnsFalse() {
        // GIVEN – a freshly created encoder (handled in @BeforeEach)
        // WHEN
        boolean result = encoder.isOutputPatternAsHeader();
        // THEN
        assertFalse(result, "A newly instantiated PatternLayoutEncoderBase should have outputPatternAsHeader set to false.");
    }

    @Test
    void givenEncoderWithHeaderFlagSet_whenIsOutputPatternAsHeader_thenReturnsTrue() {
        // GIVEN
        encoder.setOutputPatternAsHeader(true);
        // WHEN
        boolean result = encoder.isOutputPatternAsHeader();
        // THEN
        assertTrue(result, "After calling setOutputPatternAsHeader(true), isOutputPatternAsHeader() should return true.");
    }

    @Test
    void givenEncoderWithHeaderFlagUnsetAfterBeingSet_whenIsOutputPatternAsHeader_thenReturnsFalse() {
        // GIVEN
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        // WHEN
        boolean result = encoder.isOutputPatternAsHeader();
        // THEN
        assertFalse(result, "After resetting outputPatternAsHeader to false, isOutputPatternAsHeader() should return false.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalBehaviorProvider")
    void additionalBehaviorTests(String description,
                                 Consumer<PatternLayoutEncoderBase<String>> configurator,
                                 boolean expected) {
        // GIVEN – the encoder is freshly created (handled by @BeforeEach)
        configurator.accept(encoder);
        // WHEN
        boolean actual = encoder.isOutputPatternAsHeader();
        // THEN
        assertEquals(expected, actual,
                () -> "Unexpected isOutputPatternAsHeader() result after configuration: " + description);
    }
}