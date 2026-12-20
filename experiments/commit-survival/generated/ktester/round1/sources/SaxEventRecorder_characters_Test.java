package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_characters_Test {

    private ch.qos.logback.core.Context context;
    private SaxEventRecorder recorder;

    private final Locator locator = null; // not used in the tests but kept for compatibility

    @BeforeEach
    void setupBeforeEach() {
        context = new ch.qos.logback.core.ContextBase();
        // SaxEventRecorder has a constructor that accepts a Context.
        recorder = new SaxEventRecorder(context);
    }

    /**
     * Supplies the arguments for {@link #appendsToExistingBodyEvent_WithVariousInputs}.
     */
    private static Stream<Arguments> provideExistingBodyEventCases() {
        return Stream.of(
                Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e' }, 1, 3, "bcd"),
                Arguments.of(new char[] { ' ', '\t', '\n' }, 0, 3, " \t\n")
        );
    }

    public Locator getLocator() {
        return locator;
    }

    /**
     * Verify that a non‑space character sequence creates a new {@link BodyEvent}
     * when there is no preceding body event.
     */
    @Test
    void createsNewBodyEventWhenNoPreviousBodyEvent() {
        char[] chars = "hello".toCharArray();
        recorder.characters(chars, 0, chars.length);
        assertEquals(1, recorder.getSaxEventList().size(), "A BodyEvent should have been added");
        BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
        assertEquals("hello", be.getText(), "The BodyEvent should contain the supplied text");
    }

    /**
     * Verify that when the previous event is a {@link BodyEvent},
     * the new characters are appended to the existing event.
     */
    @Test
    void appendsToExistingBodyEvent() {
        // first call creates the BodyEvent
        recorder.characters("hello".toCharArray(), 0, 5);
        // second call should append
        recorder.characters("world".toCharArray(), 0, 5);
        assertEquals(1, recorder.getSaxEventList().size(), "There should still be only one BodyEvent");
        BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
        assertEquals("helloworld", be.getText(), "The second call should have been appended");
    }

    /**
     * Verify that a space‑only character sequence is ignored when there is
     * no preceding {@link BodyEvent}.
     */
    @Test
    void ignoresSpaceOnlyWhenNoPreviousBodyEvent() {
        // three spaces
        char[] spaces = "   ".toCharArray();
        recorder.characters(spaces, 0, spaces.length);
        assertTrue(recorder.getSaxEventList().isEmpty(), "Space‑only text should not create a BodyEvent");
    }

    /**
     * Verify that a space‑only character sequence is appended when the previous
     * event is a {@link BodyEvent}.
     */
    @Test
    void appendsSpaceOnlyWhenPreviousBodyEventExists() {
        // create an initial body event
        recorder.characters("a".toCharArray(), 0, 1);
        // now add a space‑only chunk
        char[] spaces = "   ".toCharArray();
        recorder.characters(spaces, 0, spaces.length);
        assertEquals(1, recorder.getSaxEventList().size(), "There should still be only one BodyEvent");
        BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
        assertEquals("a   ", be.getText(), "Space‑only text should be appended to the existing BodyEvent");
    }

    /**
     * Parameterised test for the scenario where the previous event is a {@link BodyEvent}
     * and the incoming character data should be appended (including whitespace‑only data).
     *
     * @param chars   the character array supplied to {@code characters()}
     * @param start   start index
     * @param length  length of the slice
     * @param expectedAppendedText the text that must be appended to the existing BodyEvent
     */
    @ParameterizedTest(name = "[{index}] start={1}, length={2}, expected=\"{3}\"")
    @MethodSource("provideExistingBodyEventCases")
    void appendsToExistingBodyEvent_WithVariousInputs(char[] chars, int start, int length, String expectedAppendedText) {
        // -------------------------------------------------
        // 1️⃣  Prepare a pre‑existing BodyEvent ("init")
        // -------------------------------------------------
        BodyEvent initial = new BodyEvent("init", null);
        recorder.getSaxEventList().add(initial);

        // -------------------------------------------------
        // 2️⃣  Invoke the method under test
        // -------------------------------------------------
        recorder.characters(chars, start, length);

        // -------------------------------------------------
        // 3️⃣  Verify that no new event was added and the text was appended
        // -------------------------------------------------
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size(),
                "The characters() call must not create a new SaxEvent when a BodyEvent already exists");
        BodyEvent result = (BodyEvent) events.get(0);
        assertEquals("init" + expectedAppendedText, result.getText(),
                "The BodyEvent text should be the original plus the appended slice");
    }

    /**
     * Verify that passing a {@code null} character array results in a {@link NullPointerException}.
     */
    @Test
    void throwsNullPointerExceptionWhenCharArrayIsNull() {
        assertThrows(NullPointerException.class,
                () -> recorder.characters(null, 0, 1),
                "characters(null, ...) should throw NullPointerException");
    }
}