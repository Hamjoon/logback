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
import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BodyEvent_append_Test {

    // The Locator is not used by BodyEvent.append, but the constructor requires it.
    @Mock
    Locator locatorMock;

    /**
     * Supplies the data for {@link #append_basicConcatenationScenarios}.
     *
     * Each entry contains:
     * <ul>
     *   <li>a list of strings to append (the list may contain {@code null} or empty strings)</li>
     *   <li>the expected final value of {@code BodyEvent#getText()}</li>
     * </ul>
     */
    private static Stream<Arguments> provideAppendScenarios() {
        return Stream.of(// 1) Append a non‑null string to a BodyEvent with initial null text.
        //    Expected: "nullHello"
        Arguments.of(List.of("Hello"), "nullHello"), // 2) Append a null reference.  null + null => "nullnull"
        Arguments.of(List.of((String) null), "nullnull"), // 3) Append an empty string.  null + "" => "null"
        Arguments.of(List.of(""), "null"), // 4) Two sequential appends: "Hello" then "World".
        //    Expected: "nullHelloWorld"
        Arguments.of(List.of("Hello", "World"), "nullHelloWorld"), // 5) Three consecutive appends: "A", "B", "C".
        //    Expected: "nullABC"
        Arguments.of(List.of("A", "B", "C"), "nullABC"));
    }

    @Test
    void append_concatenatesString_toExistingText() {
        // given
        String initial = "Hello";
        BodyEvent bodyEvent = new BodyEvent(initial, locatorMock);
        // when
        bodyEvent.append("World");
        // then
        assertEquals("HelloWorld", bodyEvent.getText(), "append should concatenate the supplied string to the existing text");
    }

    @Test
    void append_multipleCalls_accumulateCorrectly() {
        // given
        BodyEvent bodyEvent = new BodyEvent("A", locatorMock);
        // when
        bodyEvent.append("B");
        bodyEvent.append("C");
        bodyEvent.append("D");
        // then
        assertEquals("ABCD", bodyEvent.getText(), "multiple append calls should accumulate the strings in order");
    }

    @Test
    void append_whenInitialTextIsNull_handlesGracefully() {
        // given
        BodyEvent bodyEvent = new BodyEvent(null, locatorMock);
        // when
        bodyEvent.append("test");
        // then
        // In Java, null + "test" results in the literal "nulltest"
        assertEquals("nulltest", bodyEvent.getText(), "append should handle a null initial text by treating it as the string \"null\"");
    }

    /**
     * Parameterised test that executes a series of {@code append} calls on a freshly
     * created {@link BodyEvent} (initial text = {@code null}) and checks the final
     * value returned by {@link BodyEvent#getText()}.
     *
     * The expected results are based on Java's string concatenation semantics:
     * {@code null} is treated as the literal string {@code "null"} when concatenated.
     */
    @ParameterizedTest(name = "[{index}] appends={0} => expected=\"{1}\"")
    @MethodSource("provideAppendScenarios")
    void append_basicConcatenationScenarios(List<String> appends, String expected) {
        // given: a BodyEvent whose internal text starts as null
        BodyEvent bodyEvent = new BodyEvent(null, locatorMock);
        // when: apply each append in order
        for (String s : appends) {
            bodyEvent.append(s);
        }
        // then: the stored text should match the expected concatenation
        assertEquals(expected, bodyEvent.getText(), () -> "After appending " + appends + " the text should be \"" + expected + "\"");
    }

    @Test
    void append_initialTextNonNull_thenAppendNullString() {
        // given: initial text is "Start"
        BodyEvent bodyEvent = new BodyEvent("Start", locatorMock);
        // when: append a null reference
        bodyEvent.append(null);
        // then: "Start" + null => "Startnull"
        assertEquals("Startnull", bodyEvent.getText(), "Appending null to a non‑null initial text should result in the literal \"null\" being concatenated");
    }
}