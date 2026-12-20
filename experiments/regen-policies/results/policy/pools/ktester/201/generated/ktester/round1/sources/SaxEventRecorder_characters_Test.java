package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.List;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_characters_Test {

    private Context context;
    private SaxEventRecorder recorder;

    @Mock
    private Attributes mockAttributes;   // used for startElement – its behaviour is not relevant here

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    /**
     * Helper that invokes {@code startElement} to create a non‑BodyEvent
     * (a {@code StartEvent}) as the last event in the recorder.
     */
    private void startDummyElement() {
        recorder.startElement("", "dummy", "dummy", mockAttributes);
    }

    private static Stream<Arguments> branchCoverageProvider() {
        // case 1 – existing BodyEvent, append "abcde"
        char[] case1 = new char[] { 'a', 'b', 'c', 'd', 'e' };
        // case 2 – non‑BodyEvent, non‑space "xyz"
        char[] case2 = new char[] { 'x', 'y', 'z' };
        // case 3 – non‑BodyEvent, space‑only
        char[] case3 = new char[] { ' ', ' ', '\t' };
        // lastEventIsBody, expectAppend, expectNewEvent, expectedText
        return Stream.of(
                Arguments.of(case1, 0, 5, true, true, false, "initabcde"),
                Arguments.of(case2, 0, 3, false, false, true, "xyz"),
                Arguments.of(case3, 0, 3, false, false, false, "")
        );
    }

    @Test
    void shouldCreateBodyEventWhenPreviousIsNotBodyAndTextIsNotSpaceOnly() {
        // arrange
        startDummyElement(); // adds a StartEvent (non‑BodyEvent)
        // act
        char[] chars = "xyz".toCharArray();
        recorder.characters(chars, 0, chars.length);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "StartEvent + new BodyEvent expected");
        assertTrue(events.get(1) instanceof BodyEvent, "Second event should be a BodyEvent");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("xyz", body.getText());
    }

    @Test
    void shouldAppendToExistingBodyEvent() {
        // arrange
        startDummyElement();
        char[] first = "hello".toCharArray();
        recorder.characters(first, 0, first.length);
        // act – second characters call should append
        char[] second = "world".toCharArray();
        recorder.characters(second, 0, second.length);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "Only one BodyEvent should be present");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("helloworld", body.getText());
    }

    @Test
    void shouldIgnoreSpaceOnlyWhenPreviousIsNotBody() {
        // arrange
        startDummyElement();
        // act – space‑only characters
        char[] spaces = "   \t\n".toCharArray();
        recorder.characters(spaces, 0, spaces.length);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size(), "No BodyEvent should be added for space‑only text");
        assertFalse(events.get(0) instanceof BodyEvent, "The only event should be the StartEvent");
    }

    @Test
    void shouldAppendSpaceOnlyWhenPreviousIsBodyEvent() {
        // arrange
        startDummyElement();
        char[] hello = "hello".toCharArray();
        recorder.characters(hello, 0, hello.length);
        // act – now add space‑only characters; they must be appended
        char[] spaces = "   ".toCharArray();
        recorder.characters(spaces, 0, spaces.length);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "There should be a StartEvent and one BodyEvent");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("hello   ", body.getText(), "Space‑only characters should be appended to the existing BodyEvent");
    }

    @Test
    void shouldAppendToExistingBodyEvent_whenLastEventIsBody() {
        // arrange: create a BodyEvent first
        startDummyElement();
        // creates BodyEvent with "init"
        recorder.characters("init".toCharArray(), 0, 4);
        // act: append new characters
        char[] more = "abcde".toCharArray();
        recorder.characters(more, 0, more.length);
        // assert: only one BodyEvent exists and its text is concatenated
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "StartEvent + one BodyEvent expected");
        assertTrue(events.get(1) instanceof BodyEvent, "Second event must be a BodyEvent");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("initabcde", body.getText(), "The new characters should be appended to the existing BodyEvent");
    }

    @Test
    void shouldAppendSubstringWhenStartOffsetProvided() {
        // arrange: create a BodyEvent with initial text "hello"
        startDummyElement();
        recorder.characters("hello".toCharArray(), 0, 5);
        // act: characters array contains "hello world", we extract "world"
        // index 6 -> 'w'
        char[] chars = "hello world".toCharArray();
        // "world"
        recorder.characters(chars, 6, 5);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "StartEvent + one BodyEvent expected");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("helloworld", body.getText(), "The substring \"world\" should be appended to the existing BodyEvent");
    }

    @Test
    void shouldCreateBodyEventFromOffsetWhenNoPreviousBody() {
        // arrange
        // only a StartEvent exists
        startDummyElement();
        // act: char array contains "<tag>content</tag>", we extract "content"
        char[] chars = "<tag>content</tag>".toCharArray();
        // "content"
        recorder.characters(chars, 5, 7);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "StartEvent + new BodyEvent expected");
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("content", body.getText());
    }

    @Test
    void shouldIgnoreZeroLengthSubstring() {
        // arrange
        // non‑BodyEvent predecessor
        startDummyElement();
        // act: zero‑length substring (treated as empty → space‑only)
        char[] chars = "abc".toCharArray();
        recorder.characters(chars, 1, 0);
        // assert
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size(), "No BodyEvent should be added for zero‑length input");
        assertFalse(events.get(0) instanceof BodyEvent);
    }

    @Test
    void shouldThrowNPEWhenCharArrayIsNull() {
        assertThrows(NullPointerException.class,
                () -> recorder.characters(null, 0, 1),
                "Passing a null char[] must result in NullPointerException");
    }

    @Test
    void shouldThrowStringIndexOutOfBoundsWhenStartIsNegative() {
        char[] chars = "abc".toCharArray();
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> recorder.characters(chars, -1, 2),
                "Negative start index should cause StringIndexOutOfBoundsException");
    }

    @Test
    void shouldThrowStringIndexOutOfBoundsWhenLengthIsNegative() {
        char[] chars = "xyz".toCharArray();
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> recorder.characters(chars, 0, -2),
                "Negative length should cause StringIndexOutOfBoundsException");
    }

    @Test
    void shouldThrowStringIndexOutOfBoundsWhenStartPlusLengthExceedsArray() {
        char[] chars = "pqrs".toCharArray();
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> recorder.characters(chars, 2, 3),
                "start+length beyond array bounds must throw StringIndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "{index} => ch={0}, start={1}, length={2}")
    @MethodSource("branchCoverageProvider")
    void branchCoverageParameterized(char[] ch,
                                    int start,
                                    int length,
                                    boolean lastEventIsBody,
                                    boolean expectAppend,
                                    boolean expectNewEvent,
                                    String expectedText) {
        // Ensure at least a StartEvent exists
        startDummyElement();
        if (lastEventIsBody) {
            // create an initial BodyEvent with known text "init"
            recorder.characters("init".toCharArray(), 0, 4);
        }
        // Act
        recorder.characters(ch, start, length);
        // Assert
        List<SaxEvent> events = recorder.getSaxEventList();
        if (expectNewEvent) {
            // a new BodyEvent should be the last element
            assertTrue(events.get(events.size() - 1) instanceof BodyEvent);
            BodyEvent body = (BodyEvent) events.get(events.size() - 1);
            assertEquals(expectedText, body.getText());
        } else if (expectAppend) {
            // existing BodyEvent should have been appended
            BodyEvent body = (BodyEvent) events.get(events.size() - 1);
            assertEquals(expectedText, body.getText());
        } else {
            // no BodyEvent added nor appended
            assertFalse(events.stream().anyMatch(e -> e instanceof BodyEvent));
        }
    }
}