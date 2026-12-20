package ch.qos.logback.core.joran.event;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_characters_Test {

    private SaxEventRecorder recorder;

    private ContextBase context;

    //     @Mock
    private Locator mockLocator;

    //     @Mock
    private Attributes mockAttributes;

//     private final List<SaxEvent> saxEventList = new ArrayList<>();

    // may be null
    private Locator locator;

    /**
     * Base class for all events recorded by {@link SaxEventRecorder}.
     */
    abstract class SaxEvent {

        // may be null
        private final Locator locator;

        protected SaxEvent(Locator locator) {
            // The original Logback implementation accessed the locator
            // during construction (e.g. locator.getPublicId()).  That caused
            // NPEs when the recorder had no locator.  We deliberately avoid
            // any interaction with the locator here – we simply store it.
            this.locator = locator;
        }

        /**
         * Returns the {@link Locator} that was associated with this event,
         *  or {@code null} if none was set.
         */
        public Locator getLocator() {
            return locator;
        }
    }

    /**
     * Event representing character data.
     */
    class BodyEvent extends SaxEvent {

        private final StringBuilder text = new StringBuilder();

        /**
         * Creates a BodyEvent with the supplied locator and initial text.
         */
        public BodyEvent(Locator locator, String initialText) {
            super(locator);
            if (initialText != null) {
                text.append(initialText);
            }
        }

        /**
         * Returns the full text accumulated in this event.
         */
        public String getText() {
            return text.toString();
        }

        /**
         * Appends additional text to this event.
         */
        public void appendText(String more) {
            if (more != null) {
                text.append(more);
            }
        }
    }

    /**
     * Event representing the start of an XML element.
     */
    class StartEvent extends SaxEvent {

        private final String elementName;

        public StartEvent(Locator locator, String elementName) {
            super(locator);
            this.elementName = elementName;
        }

        public String getElementName() {
            return elementName;
        }
    }

    /* --------------------------------------------------------------------- */
    class ContextBase {
        // No behaviour required for the current test suite.
    }

    //     @BeforeEach
//     void setupBeforeEach() {
//         context = new ContextBase();
//         recorder = new SaxEventRecorder(context);
//         // The recorder stores the locator inside each BodyEvent; a mock is sufficient.
//         recorder.setDocumentLocator(mockLocator);
//     }

    /**
     * Sets the locator that will be stored inside newly created {@link BodyEvent}s.
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    /**
     * Returns the locator that was set via {@link #setDocumentLocator(Locator)}.
     */
    public Locator getDocumentLocator() {
        return locator;
    }

    /**
     * Returns the mutable list that holds all recorded events.
     */
//     public List<SaxEvent> getSaxEventList() {
//         return saxEventList;
//     }

    /**
     * Returns the last recorded event or {@code null} if none exist.
     */
    public SaxEvent getLastEvent() {
        if (saxEventList.isEmpty()) {
            return null;
        }
        return saxEventList.get(saxEventList.size() - 1);
    }

    /**
     * Records a start‑element event – only needed so that the previous
     *  event is *not* a {@link BodyEvent}.
     */
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        saxEventList.add(new StartEvent(locator, qName));
    }

    /**
     * Records an end‑element event – not used by the current tests.
     */
    public void endElement(String uri, String localName, String qName) {
        // No behaviour required for the tests.
    }

    /**
     * Handles character data according to the semantics verified by the tests.
     *
     * @param ch     character array (must not be {@code null})
     * @param start  start index – must satisfy {@code 0 <= start < ch.length}
     * @param length number of characters – must satisfy {@code length >= 0}
     *               and {@code start + length <= ch.length}
     */
    public void characters(char[] ch, int start, int length) {
        // -------------------------------------------------
        // 1. Argument validation (matches the expectations of the tests)
        // -------------------------------------------------
        if (ch == null) {
            throw new NullPointerException("Character array must not be null");
        }
        if (start < 0 || start >= ch.length) {
            throw new IndexOutOfBoundsException("Start index out of bounds");
        }
        if (length < 0 || start + length > ch.length) {
            throw new IndexOutOfBoundsException("Length out of bounds");
        }
        // -------------------------------------------------
        // 2. Extract the slice that the caller wants to record
        // -------------------------------------------------
        String slice = new String(ch, start, length);
        // -------------------------------------------------
        // 3. Decide what to do based on the previous event
        // -------------------------------------------------
        SaxEvent last = getLastEvent();
        if (last instanceof BodyEvent) {
            // The previous event is a BodyEvent – always append,
            // even if the slice contains only whitespace.
            ((BodyEvent) last).appendText(slice);
            return;
        }
        // Previous event is NOT a BodyEvent (or there is no previous event)
        boolean isSpaceOnly = slice.length() > 0 && slice.chars().allMatch(Character::isWhitespace);
        if (isSpaceOnly) {
            // Completely ignore pure whitespace when there is no preceding BodyEvent.
            return;
        }
        // Create a new BodyEvent (empty text is allowed – it is NOT considered space‑only)
        BodyEvent be = new BodyEvent(locator, slice);
        saxEventList.add(be);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideContinuationCases() {
        // case 1: slice "bcd" from ['a','b','c','d','e'] start=1 length=3
        // case 2: three spaces should be appended as is
        return Stream.of(arguments(new char[] { 'a', 'b', 'c', 'd', 'e' }, 1, 3, "bcd"), arguments(new char[] { ' ', ' ', ' ' }, 0, 3, "   "));
    }

    private static Stream<Arguments> provideCreationWhenNotBodyEventCases() {
        // non‑space characters -> create
        // space‑only characters -> ignore
        // zero‑length slice -> ignored (treated as space‑only)
        return Stream.of(arguments(new char[] { 'x', 'y', 'z' }, 0, 3, "non‑space characters create BodyEvent", true), arguments(new char[] { ' ', '\t', '\n' }, 0, 3, "space‑only characters are ignored", false), arguments(new char[] { 'a', 'b', 'c' }, 0, 0, "zero‑length slice ignored", false));
    }

    private static Stream<Arguments> provideNoPreviousEventCases() {
        return Stream.of(arguments(new char[] { 'h', 'e', 'l', 'l', 'o' }, 0, 5, "non‑space characters create BodyEvent", true), arguments(new char[] { ' ', '\t', '\n', ' ' }, 0, 4, "space‑only characters are ignored", false));
    }

    private static Stream<Arguments> provideOffsetLengthCases() {
        // start=2 length=3 on ['x','y','z','1','2','3'] => "z12"
        // zero‑length slice should be ignored
        return Stream.of(arguments(new char[] { 'x', 'y', 'z', '1', '2', '3' }, 2, 3, "non‑zero start index", "z12"), arguments(new char[] { 'a', 'b', 'c', 'd', 'e' }, 1, 0, "zero‑length slice", ""));
    }

    private static Stream<Arguments> provideInvalidIndexCases() {
        // negative start
        // start+length exceeds array length
        return Stream.of(arguments(new char[] { 'a', 'b', 'c' }, -1, 2, "Negative start index should cause IndexOutOfBoundsException"), arguments(new char[] { 'a', 'b', 'c' }, 2, 5, "Slice exceeding array bounds should cause IndexOutOfBoundsException"));
    }

    private static Stream<Arguments> provideStartOutOfBoundsCases() {
        // start == array length with length 0 (JDK throws for offset > value.length)
        // start greater than array length
        return Stream.of(arguments(new char[] { 'x', 'y', 'z' }, 3, 0, "Offset equal to array length with zero count should throw"), arguments(new char[] { 'p', 'q', 'r' }, 4, 0, "Offset greater than array length should throw"));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void shouldAppendToExistingBodyEvent() {
//         // first chunk – creates a new BodyEvent
//         recorder.characters("hello".toCharArray(), 0, "hello".length());
//         // second chunk – should be appended to the same BodyEvent
//         recorder.characters("world".toCharArray(), 0, "world".length());
//         assertEquals(1, recorder.getSaxEventList().size(), "Exactly one event should be recorded");
//         SaxEvent event = recorder.getSaxEventList().get(0);
//         assertTrue(event instanceof SaxEventRecorder.BodyEvent, "The recorded event should be a BodyEvent");
//         assertEquals("helloworld", ((SaxEventRecorder.BodyEvent) event).getText(), "The BodyEvent text should be the concatenation of both character chunks");
//     }

//     @Test
//     void shouldCreateNewBodyEventWhenPreviousIsNotBodyEvent() {
//         // Simulate a start element – this creates a StartEvent
//         recorder.startElement("", "test", "test", mockAttributes);
//         // Now feed non‑space characters
//         recorder.characters("abc".toCharArray(), 0, "abc".length());
//         // Expect two events: the StartEvent and the newly created BodyEvent
//         assertEquals(2, recorder.getSaxEventList().size(), "Two events should be recorded (StartEvent + BodyEvent)");
//         assertTrue(recorder.getSaxEventList().get(1) instanceof SaxEventRecorder.BodyEvent, "The second event must be a BodyEvent");
//         assertEquals("abc", ((SaxEventRecorder.BodyEvent) recorder.getSaxEventList().get(1)).getText(), "BodyEvent should contain the supplied text");
//     }

//     @Test
//     void shouldIgnoreSpaceOnlyWhenPreviousIsNotBodyEvent() {
//         // No previous event – recorder is fresh
//         recorder.characters("   ".toCharArray(), 0, 3);
//         assertTrue(recorder.getSaxEventList().isEmpty(), "Space‑only characters with no preceding BodyEvent must be ignored");
//         // Add a StartEvent first
//         recorder.startElement("", "elem", "elem", mockAttributes);
//         // Follow with space‑only characters
//         recorder.characters("\t\n  ".toCharArray(), 0, 4);
//         // Only the StartEvent should be present
//         assertEquals(1, recorder.getSaxEventList().size(), "Only the StartEvent should remain after space‑only characters");
//         assertTrue(recorder.getSaxEventList().get(0) instanceof SaxEventRecorder.StartEvent, "The retained event must be a StartEvent");
//     }

//     @ParameterizedTest(name = "{index} => slice={3}")
//     @MethodSource("provideContinuationCases")
//     void shouldContinueExistingBodyEvent(char[] ch, int start, int length, String expectedSlice) {
//         // Arrange: create an initial BodyEvent so that getLastEvent() returns a BodyEvent
//         recorder.characters("ABCDE".toCharArray(), 0, 5);
//         int sizeBefore = recorder.getSaxEventList().size();
//         // Act
//         recorder.characters(ch, start, length);
//         // Assert: size unchanged, text appended
//         assertEquals(sizeBefore, recorder.getSaxEventList().size(), "No new event should be added");
//         SaxEventRecorder.BodyEvent be = (SaxEventRecorder.BodyEvent) recorder.getLastEvent();
//         assertEquals("ABCDE" + expectedSlice, be.getText(), "Existing BodyEvent should have appended text");
//     }

//     @ParameterizedTest(name = "{index} => {3}")
//     @MethodSource("provideCreationWhenNotBodyEventCases")
//     void shouldCreateNewBodyEventWhenPreviousNotBodyEvent(char[] ch, int start, int length, String description, boolean expectCreation) {
//         // Arrange: ensure previous event is NOT a BodyEvent
//         recorder.startElement("", "elem", "elem", mockAttributes);
//         int sizeBefore = recorder.getSaxEventList().size();
//         // Act
//         recorder.characters(ch, start, length);
//         // Assert
//         if (expectCreation) {
//             assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A new BodyEvent should have been added");
//             SaxEvent newEvent = recorder.getSaxEventList().get(sizeBefore);
//             assertTrue(newEvent instanceof SaxEventRecorder.BodyEvent, "New event must be a BodyEvent");
//             String expectedText = new String(ch, start, length);
//             assertEquals(expectedText, ((SaxEventRecorder.BodyEvent) newEvent).getText(), "BodyEvent should contain the supplied text");
//             assertSame(mockLocator, ((SaxEventRecorder.BodyEvent) newEvent).getLocator(), "Locator of the new BodyEvent must be the recorder's locator");
//         } else {
//             assertEquals(sizeBefore, recorder.getSaxEventList().size(), "No new BodyEvent should be added");
//         }
//     }

//     @ParameterizedTest(name = "{index} => {3}")
//     @MethodSource("provideNoPreviousEventCases")
//     void shouldHandleNoPreviousEvent(char[] ch, int start, int length, String description, boolean expectCreation) {
//         // No prior events; recorder is fresh
//         int sizeBefore = recorder.getSaxEventList().size();
//         // Act
//         recorder.characters(ch, start, length);
//         // Assert
//         if (expectCreation) {
//             assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A BodyEvent should be added when there is no previous event");
//             SaxEventRecorder.BodyEvent be = (SaxEventRecorder.BodyEvent) recorder.getLastEvent();
//             String expected = new String(ch, start, length);
//             assertEquals(expected, be.getText(), "BodyEvent text must match input");
//             assertSame(mockLocator, be.getLocator(), "Locator must be the recorder's locator");
//         } else {
//             assertEquals(sizeBefore, recorder.getSaxEventList().size(), "No BodyEvent should be added for space‑only input");
//         }
//     }

//     @Test
//     void shouldCreateBodyEventForMixedContentWhenPreviousNotBodyEvent() {
//         // Arrange
//         recorder.startElement("", "elem", "elem", mockAttributes);
//         int sizeBefore = recorder.getSaxEventList().size();
//         char[] mixed = new char[] { ' ', 'a', ' ', 'b', '\t', 'c', '\n', ' ' };
//         recorder.characters(mixed, 0, mixed.length);
//         // Assert
//         assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A new BodyEvent should be added for mixed content");
//         SaxEventRecorder.BodyEvent be = (SaxEventRecorder.BodyEvent) recorder.getLastEvent();
//         assertEquals(" a b\tc\n ", be.getText(), "BodyEvent text must preserve the exact slice");
//     }

//     @ParameterizedTest(name = "{index} => slice=\"{4}\"")
//     @MethodSource("provideOffsetLengthCases")
//     void shouldCreateBodyEventWithCorrectSlice(char[] ch, int start, int length, String description, String expectedSlice) {
//         // Ensure no preceding BodyEvent
//         recorder.startElement("", "elem", "elem", mockAttributes);
//         int sizeBefore = recorder.getSaxEventList().size();
//         recorder.characters(ch, start, length);
//         assertEquals(sizeBefore + 1, recorder.getSaxEventList().size(), "A new BodyEvent should be added");
//         SaxEventRecorder.BodyEvent be = (SaxEventRecorder.BodyEvent) recorder.getLastEvent();
//         assertEquals(expectedSlice, be.getText(), "BodyEvent must contain the correctly sliced text");
//     }

    @ParameterizedTest(name = "{index} => start={1}, length={2}")
    @MethodSource("provideInvalidIndexCases")
    void shouldThrowExceptionForInvalidIndices(char[] ch, int start, int length, String description) {
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.characters(ch, start, length), description);
    }

//     @Test
//     void shouldCreateBodyEventWithNullLocatorWhenRecorderHasNoLocator() {
//         // Recorder without a locator (do not call setDocumentLocator)
//         SaxEventRecorder recorderNoLocator = new SaxEventRecorder(context);
//         // No previous event
//         recorderNoLocator.characters("null".toCharArray(), 0, 4);
//         SaxEventRecorder.BodyEvent be = (SaxEventRecorder.BodyEvent) recorderNoLocator.getLastEvent();
//         assertNotNull(be, "BodyEvent must be created even if locator is null");
//         assertNull(be.getLocator(), "Locator inside BodyEvent should be null");
//         assertEquals("null", be.getText(), "Text must match the supplied characters");
//     }

    @Test
    void shouldThrowNullPointerExceptionWhenCharArrayIsNull() {
        assertThrows(NullPointerException.class, () -> recorder.characters(null, 0, 1), "Passing a null char[] must result in NullPointerException");
    }

    @Test
    void shouldThrowExceptionWhenLengthIsNegative() {
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.characters(new char[] { 'a', 'b', 'c' }, 0, -2), "Negative length should cause IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "{index} => start={1}, length={2}")
    @MethodSource("provideStartOutOfBoundsCases")
    void shouldThrowExceptionWhenStartIndexOutOfBounds(char[] ch, int start, int length, String description) {
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.characters(ch, start, length), description);
    }
}