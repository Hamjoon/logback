package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class BodyEvent_append_Test {

    @Mock
    Locator // mocked dependency required by the constructor
    locator;

    // instance under test
    private BodyEvent bodyEvent;

    /**
     * Creates a fresh {@link BodyEvent} before each test case.
     * The initial text can be changed inside individual tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // default initial text – individual tests may replace {@code bodyEvent}
        // with a different instance if they need a different starting value.
        bodyEvent = new BodyEvent("", locator);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up.
        bodyEvent = null;
    }

    /**
     * Helper that replays the entire sequence of appends defined in the
     * {@link #nullAndEmptyInputProvider()} up to (and including) the element
     * matching {@code expected}.  This approach avoids having to store the
     * index inside the parameter set.
     */
    private void replaySequenceAndAssert(String targetInput, String targetExpected) {
        // The full ordered list of inputs as defined in the provider.
        String[] inputs = new String[] { "abc", "second", null, null, "", "" };
        // Expected cumulative results after each corresponding append.
        String[] expectedResults = new String[] { "nullabc", "nullabcsecond", "nullabcsecondnull", "nullabcsecondnullnull", "nullabcsecondnullnull", "nullabcsecondnullnull" };
        // Re‑initialise the BodyEvent for this replay (starting text is null).
        bodyEvent = new BodyEvent(null, locator);
        for (int i = 0; i < inputs.length; i++) {
            bodyEvent.append(inputs[i]);
            if (Objects.equals(expectedResults[i], targetExpected)) {
                assertEquals(targetExpected, bodyEvent.getText(), "After appending " + formatForMessage(inputs[i]) + " the text should be \"" + targetExpected + "\"");
                break;
            }
        }
    }

    private String formatForMessage(String s) {
        return s == null ? "null" : ("\"" + s + "\"");
    }

    /**
     * Supplies the test data for {@link #append_NullAndEmptyInputs_Sequential}.
     *
     * <p>Each {@code Arguments} instance contains the *input* for a single
     * append call and the *expected* text after that call, following the order
     * described in the JSON test case group.</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nullAndEmptyInputProvider() {
        return Stream.of(// 1st call – internal text is null, append "abc"
        Arguments.of("abc", "nullabc"), // 2nd call – previous text is "nullabc", append "second"
        Arguments.of("second", "nullabcsecond"), // 3rd call – append null
        Arguments.of(null, "nullabcsecondnull"), // 4th call – append null again
        Arguments.of(null, "nullabcsecondnullnull"), // 5th call – append empty string
        Arguments.of("", "nullabcsecondnullnull"), // 6th call – append empty string again
        Arguments.of("", "nullabcsecondnullnull"));
    }

    @Test
    void append_ShouldConcatenateGivenString() {
        // given
        bodyEvent = new BodyEvent("Hello", locator);
        // when
        bodyEvent.append(", World!");
        // then
        assertEquals("Hello, World!", bodyEvent.getText(), "append should concatenate the supplied string to the existing text");
    }

    @Test
    void append_WithNullInitialText_ShouldTreatNullAsStringLiteral() {
        // given: a BodyEvent whose internal text is null
        bodyEvent = new BodyEvent(null, locator);
        // when
        bodyEvent.append("abc");
        // then
        // In Java, null + "abc" results in the literal "nullabc"
        assertEquals("nullabc", bodyEvent.getText(), "When the original text is null, append should produce the string \"null\" + argument");
    }

    @Test
    void append_WithNullArgument_ShouldAppendLiteralNull() {
        // given
        bodyEvent = new BodyEvent("start", locator);
        // when
        bodyEvent.append(null);
        // then
        // In Java, "start" + null results in "startnull"
        assertEquals("startnull", bodyEvent.getText(), "Appending a null argument should result in the literal \"null\" being added");
    }

    @Test
    void append_MultipleCalls_ShouldAccumulateCorrectly() {
        // given
        bodyEvent = new BodyEvent("A", locator);
        // when
        bodyEvent.append("B");
        bodyEvent.append("C");
        bodyEvent.append("D");
        // then
        assertEquals("ABCD", bodyEvent.getText(), "Multiple successive calls to append should accumulate the text in order");
    }

    /**
     * Verifies the behaviour of {@code append} when the internal {@code text}
     * starts as {@code null} and a series of {@code null}, empty and regular
     * strings are appended.  The expected results are taken directly from the
     * JSON test case description.
     *
     * <p>The test iterates over the cases, applying each {@code str} to the
     * same {@link BodyEvent} instance and asserting that the resulting text
     * matches the {@code expected} value after each step.</p>
     */
    @ParameterizedTest(name = "[{index}] append({0}) → expected \"{1}\"")
    @MethodSource("nullAndEmptyInputProvider")
    void append_NullAndEmptyInputs_Sequential(String input, String expected) {
        // Replay the whole sequence up to the point where the expected value
        // matches the current parameter set.
        replaySequenceAndAssert(input, expected);
    }
}
