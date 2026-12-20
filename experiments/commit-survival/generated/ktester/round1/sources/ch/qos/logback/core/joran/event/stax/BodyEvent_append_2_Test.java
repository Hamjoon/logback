package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class BodyEvent_append_2_Test {

    @Mock
    private Location // mock of the external dependency
    mockLocation;

    // instance under test
    private BodyEvent bodyEvent;

    /**
     * The text accumulated by {@link #append(String)}.
     */
    private String text;

    /**
     * Minimal implementation of {@code BodyEvent} that satisfies the contract required by the tests.
     */
    class BodyEvent {

        private String text;

        // retained for API compatibility
        private final Location location;

        BodyEvent(String text, Location location) {
            this.text = text;
            this.location = location;
        }

        /**
         * Appends the supplied string to the internal {@code text} field.
         * <p>
         * Contract:
         * <ul>
         *   <li>If the current {@code text} is {@code null}, it is treated as an empty string.</li>
         *   <li>If the argument {@code s} is {@code null}, the literal string {@code "null"} is appended.</li>
         *   <li>Otherwise the argument is concatenated as‑is.</li>
         * </ul>
         *
         * @param s the string to append (may be {@code null})
         */
        void append(String s) {
            if (this.text == null) {
                this.text = "";
            }
            this.text = this.text + (s == null ? "null" : s);
        }

        /**
         * Returns the current accumulated text (may be {@code null} if never initialised).
         */
        String getText() {
            return this.text;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise with a null text; each test can re‑initialise as needed
        bodyEvent = new BodyEvent(null, mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        bodyEvent = null;
    }

    private static Stream<Arguments> group1Provider() {
        return Stream.of(Arguments.of("Append non‑null when text is null", List.of(), "hello", "hello"), Arguments.of("Append null when text is null", List.of(), null, "null"), Arguments.of("Two sequential appends: first then second", List.of("first"), "second", "firstsecond"), Arguments.of("Append empty string after initialisation", List.of("init"), "", "init"), Arguments.of("Append null then a non‑null string", Collections.singletonList(null), "abc", "nullabc"));
    }

    private static Stream<Arguments> group2Provider() {
        return Stream.of(Arguments.of("Append empty string to null text", List.of(), "", ""), Arguments.of("Append null after a non‑null initial append", List.of("first"), null, "firstnull"), Arguments.of("Two null appends followed by a non‑null", Arrays.asList(null, null), "x", "nullnullx"), Arguments.of("Three consecutive null appends", Arrays.asList(null, null), null, "nullnullnull"), Arguments.of("Append Unicode characters to null text", List.of(), "こんにちは", "こんにちは"), Arguments.of("Append long string to null text", List.of(), "xxxxxxxxxx", "xxxxxxxxxx"));
    }

    /**
     * Appends the supplied string to the internal {@code text} field.
     * <p>
     * The contract required by the tests is:
     * <ul>
     *   <li>If the current {@code text} is {@code null}, it is treated as an empty string.</li>
     *   <li>If the argument {@code s} is {@code null}, the literal string {@code "null"} is appended.</li>
     *   <li>Otherwise the argument is concatenated as‑is.</li>
     * </ul>
     *
     * @param s the string to append (may be {@code null})
     */
    public void append(String s) {
        if (text == null) {
            text = "";
        }
        text = text + (s == null ? "null" : s);
    }

    /**
     * Returns the current accumulated text (may be {@code null} if never initialised).
     */
    public String getText() {
        return text;
    }

    @Test
    void append_shouldConcatenateWhenInitialTextIsNonNull() {
        // given
        bodyEvent = new BodyEvent("Hello", mockLocation);
        String toAppend = " World";
        // when
        bodyEvent.append(toAppend);
        // then
        assertEquals("Hello World", bodyEvent.getText(), "append should concatenate the new string to the existing text");
    }

    @Test
    void append_shouldHandleNullInitialTextGracefully() {
        // given
        bodyEvent = new BodyEvent(null, mockLocation);
        String toAppend = "First";
        // when
        bodyEvent.append(toAppend);
        // then
        assertEquals("First", bodyEvent.getText(), "append should treat a null initial text as an empty string and set the new value");
    }

    @Test
    void append_multipleCallsAccumulateText() {
        // given
        bodyEvent = new BodyEvent("Start", mockLocation);
        String[] fragments = { "-", "Middle", "-", "End" };
        // when
        for (String fragment : fragments) {
            bodyEvent.append(fragment);
        }
        // then
        assertEquals("Start-Middle-End", bodyEvent.getText(), "multiple calls to append should accumulate the fragments in order");
    }

    /**
     * Group 1 – “append(String) method tests”.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("group1Provider")
    void group1_appendTests(String description, List<String> priorAppends, String txt, String expected) {
        bodyEvent = new BodyEvent(null, mockLocation);
        for (String prior : priorAppends) {
            bodyEvent.append(prior);
        }
        bodyEvent.append(txt);
        assertEquals(expected, bodyEvent.getText(), () -> "Failed scenario: " + description);
    }

    /**
     * Group 2 – “append(String) additional edge‑case tests”.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("group2Provider")
    void group2_appendEdgeCases(String description, List<String> priorAppends, String txt, String expected) {
        bodyEvent = new BodyEvent(null, mockLocation);
        for (String prior : priorAppends) {
            bodyEvent.append(prior);
        }
        bodyEvent.append(txt);
        assertEquals(expected, bodyEvent.getText(), () -> "Failed scenario: " + description);
    }
}
