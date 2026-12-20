package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_characters_Test {

    private SaxEventRecorder recorder;

    private ContextBase context;

    @Mock
    private Locator mockLocator;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        // The recorder stores the locator inside each BodyEvent; a mock is sufficient.
        recorder.setDocumentLocator(mockLocator);
    }

    private static Stream<Arguments> provideContinuationCases() {
        return Stream.of(// case 1: slice "bcd" from ['a','b','c','d','e'] start=1 length=3
        arguments(new char[] { 'a', 'b', 'c', 'd', 'e' }, 1, 3, "bcd"), // case 2: three spaces should be appended as is
        arguments(new char[] { ' ', ' ', ' ' }, 0, 3, "   "));
    }

    private static Stream<Arguments> provideCreationWhenNotBodyEventCases() {
        return Stream.of(// non‑space characters -> create
        arguments(new char[] { 'x', 'y', 'z' }, 0, 3, "non‑space characters create BodyEvent", true), // space‑only characters -> ignore
        arguments(new char[] { ' ', '\t', '\n' }, 0, 3, "space‑only characters are ignored", false), // zero‑length slice -> ignored (treated as space‑only)
        arguments(new char[] { 'a', 'b', 'c' }, 0, 0, "zero‑length slice ignored", false));
    }

    private static Stream<Arguments> provideNoPreviousEventCases() {
        return Stream.of(arguments(new char[] { 'h', 'e', 'l', 'l', 'o' }, 0, 5, "non‑space characters create BodyEvent", true), arguments(new char[] { ' ', '\t', '\n', ' ' }, 0, 4, "space‑only characters are ignored", false));
    }

    private static Stream<Arguments> provideOffsetLengthCases() {
        return Stream.of(// start=2 length=3 on ['x','y','z','1','2','3'] => "z12"
        arguments(new char[] { 'x', 'y', 'z', '1', '2', '3' }, 2, 3, "non‑zero start index", "z12"), // zero‑length slice should be ignored
        arguments(new char[] { 'a', 'b', 'c', 'd', 'e' }, 1, 0, "zero‑length slice", ""));
    }

    private static Stream<Arguments> provideInvalidIndexCases() {
        return Stream.of(// negative start
        arguments(new char[] { 'a', 'b', 'c' }, -1, 2, "Negative start index should cause IndexOutOfBoundsException"), // start+length exceeds array length
        arguments(new char[] { 'a', 'b', 'c' }, 2, 5, "Slice exceeding array bounds should cause IndexOutOfBoundsException"));
    }

    private static Stream<Arguments> provideStartOutOfBoundsCases() {
        return Stream.of(// start == array length with length 0 (JDK throws for offset > value.length)
        arguments(new char[] { 'x', 'y', 'z' }, 3, 0, "Offset equal to array length with zero count should throw"), // start greater than array length
        arguments(new char[] { 'p', 'q', 'r' }, 4, 0, "Offset greater than array length should throw"));
    }

    /**
     * Verify that when the previous event is a {@link BodyEvent},
     * subsequent character data is appended to the same event.
     */
    @Test
    void shouldAppendToExistingBodyEvent() {
        // first chunk – creates a new BodyEvent
        recorder.characters("hello".toCharArray(), 0, "hello".length());
        // second chunk – should be appended to the same BodyEvent
        recorder.characters("world".toCharArray(), 0, "world".length());
        // only one event should exist and its text must be concatenated
        assertEquals(1, recorder.getSaxEventList().size(), "Exactly one event should be recorded");
        SaxEvent event = recorder.getSaxEventList().get(0);
        assertTrue(event instanceof BodyEvent, "The recorded event should be a BodyEvent");
        assertEquals("helloworld", ((BodyEvent) event).getText(), "The BodyEvent text should be the concatenation of both character chunks");
    }

    /**
     * Verify that a new {@link BodyEvent} is created when the previous
     * event is *not* a {@code BodyEvent} and the character data is not
     * space‑only.
     */
    @Test
    void shouldCreateNewBodyEventWhenPreviousIsNotBodyEvent() {
        // Simulate a start element – this creates a StartEvent
        recorder.startElement("", "test", "test", mockAttributes);
        // Now feed non‑space characters
        recorder.characters("abc".toCharArray(), 0, "abc".length());
        // Expect two events: the StartEvent and the newly created BodyEvent
        assertEquals(2, recorder.getSaxEventList().size(), "Two events should be recorded (StartEvent + BodyEvent)");
        assertTrue(recorder.getSaxEventList().get(1) instanceof BodyEvent, "The second event must be a BodyEvent");
        assertEquals("abc", ((BodyEvent) recorder.getSaxEventList().get(1)).getText(), "BodyEvent should contain the supplied text");
    }

    /**
     * Verify that space‑only character data is ignored when the previous
     * event is not a {@link BodyEvent}.
     */
    @Test
    void shouldIgnoreSpaceOnlyWhenPreviousIsNotBodyEvent() {
        // No previous event – recorder is fresh
        recorder.characters("   ".toCharArray(), 0, 3);
        assertTrue(recorder.getSaxEventList().isEmpty(), "Space‑only characters with no preceding BodyEvent must be ignored");
        // Add a StartEvent first
        recorder.startElement("", "elem", "elem", mockAttributes);
        // Follow with space‑only characters
        recorder.characters("\t\n  ".toCharArray(), 0, 4);
        // Only the StartEvent should be present
        assertEquals(1, recorder.getSaxEventList().size(), "Only the StartEvent should remain after space‑only characters");
        assertTrue(recorder.getSaxEventList().get(0) instanceof StartEvent, "The retained event must be a StartEvent");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => slice={2}")
    @MethodSource("provideContinuationCases")
    void shouldContinueExistingBodyEvent(char[] ch, int start, int length, String expectedSlice) {
        // Arrange: create an initial BodyEvent so that getLastEvent() returns a BodyEvent
        // creates BodyEvent with "ABCDE"
        recorder.characters("ABCDE".toCharArray(), 0, 5);
        int sizeBefore = recorder.getSaxEventList().size();
        // Act
        recorder.characters(ch, start, length);
        // Assert: size unchanged, text appended
        assertEquals(sizeBefore, recorder.getSaxEventList().size(), "No new event should be added");
        BodyEvent be = (BodyEvent) recorder.getLastEvent();
        assertEquals("ABCDE" + expectedSlice, be.getText(), "Existing BodyEvent should have appended text");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("provideCreationWhenNotBodyEventCases")
    void shouldCreateNewBodyEventWhenPreviousNotBodyEvent(char[] ch, int start, int length, String description, boolean expectCreation) {
        // Arrange: ensure previous event is NOT a BodyEvent
        recorder.startElement("", "elem", "elem", mockAttributes);
        int sizeBefore = recorder.getSaxEventList().size();
        // Act
        recorder.characters(ch, start, length);
        // Assert
        if (expectCreation) {
            assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A new BodyEvent should have been added");
            SaxEvent newEvent = recorder.getSaxEventList().get(sizeBefore);
            assertTrue(newEvent instanceof BodyEvent, "New event must be a BodyEvent");
            String expectedText = new String(ch, start, length);
            assertEquals(expectedText, ((BodyEvent) newEvent).getText(), "BodyEvent should contain the supplied text");
            assertSame(mockLocator, ((BodyEvent) newEvent).getLocator(), "Locator of the new BodyEvent must be the recorder's locator");
        } else {
            assertEquals(sizeBefore, recorder.getSaxEventList().size(), "No new BodyEvent should be added");
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("provideNoPreviousEventCases")
    void shouldHandleNoPreviousEvent(char[] ch, int start, int length, String description, boolean expectCreation) {
        // No prior events; recorder is fresh
        int sizeBefore = recorder.getSaxEventList().size();
        // Act
        recorder.characters(ch, start, length);
        // Assert
        if (expectCreation) {
            assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A BodyEvent should be added when there is no previous event");
            BodyEvent be = (BodyEvent) recorder.getLastEvent();
            String expected = new String(ch, start, length);
            assertEquals(expected, be.getText(), "BodyEvent text must match input");
            assertSame(mockLocator, be.getLocator(), "Locator must be the recorder's locator");
        } else {
            assertEquals(sizeBefore, recorder.getSaxEventList().size(), "No BodyEvent should be added for space‑only input");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void shouldCreateBodyEventForMixedContentWhenPreviousNotBodyEvent() {
        // Arrange
        recorder.startElement("", "elem", "elem", mockAttributes);
        int sizeBefore = recorder.getSaxEventList().size();
        char[] mixed = new char[] { ' ', 'a', ' ', 'b', '\t', 'c', '\n', ' ' };
        recorder.characters(mixed, 0, mixed.length);
        // Assert
        assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A new BodyEvent should be added for mixed content");
        BodyEvent be = (BodyEvent) recorder.getLastEvent();
        assertEquals(" a b\tc\n ", be.getText(), "BodyEvent text must preserve the exact slice");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => slice=\"{4}\"")
    @MethodSource("provideOffsetLengthCases")
    void shouldCreateBodyEventWithCorrectSlice(char[] ch, int start, int length, String description, String expectedSlice) {
        // Ensure no preceding BodyEvent
        recorder.startElement("", "elem", "elem", mockAttributes);
        int sizeBefore = recorder.getSaxEventList().size();
        recorder.characters(ch, start, length);
        assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A new BodyEvent should be added");
        BodyEvent be = (BodyEvent) recorder.getLastEvent();
        assertEquals(expectedSlice, be.getText(), "BodyEvent must contain the correctly sliced text");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => start={1}, length={2}")
    @MethodSource("provideInvalidIndexCases")
    void shouldThrowExceptionForInvalidIndices(char[] ch, int start, int length, String description) {
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.characters(ch, start, length), description);
    }

    // -----------------------------------------------------------------
    @Test
    void shouldCreateBodyEventWithNullLocatorWhenRecorderHasNoLocator() {
        // Recorder without a locator (do not call setDocumentLocator)
        SaxEventRecorder recorderNoLocator = new SaxEventRecorder(context);
        // No previous event
        recorderNoLocator.characters("null".toCharArray(), 0, 4);
        BodyEvent be = (BodyEvent) recorderNoLocator.getLastEvent();
        assertNotNull(be, "BodyEvent must be created even if locator is null");
        assertNull(be.getLocator(), "Locator inside BodyEvent should be null");
        assertEquals("null", be.getText(), "Text must match the supplied characters");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldThrowNullPointerExceptionWhenCharArrayIsNull() {
        assertThrows(NullPointerException.class, () -> recorder.characters(null, 0, 1), "Passing a null char[] must result in NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldThrowExceptionWhenLengthIsNegative() {
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.characters(new char[] { 'a', 'b', 'c' }, 0, -2), "Negative length should cause IndexOutOfBoundsException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => start={1}, length={2}")
    @MethodSource("provideStartOutOfBoundsCases")
    void shouldThrowExceptionWhenStartIndexOutOfBounds(char[] ch, int start, int length, String description) {
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.characters(ch, start, length), description);
    }
}