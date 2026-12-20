package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import java.util.List;
import java.util.ArrayList;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.LocatorImpl;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_characters_Test {

    private ch.qos.logback.core.Context context;

    private SaxEventRecorder recorder;

    // not used in the tests but kept for compatibility
    private final Locator locator = null;

    /**
     * List that holds the recorded events.
     */
    private final List<SaxEvent> saxEventList = new ArrayList<>();

    class SaxEvent {

        private final Locator locator;

        SaxEvent(Locator locator) {
            // The original Logback code copies the supplied locator to avoid later
            // mutation.  Using LocatorImpl's copy‑constructor achieves the same.
            this.locator = (locator != null) ? new LocatorImpl(locator) : new LocatorImpl();
        }

        public Locator getLocator() {
            return locator;
        }
    }

    class BodyEvent extends SaxEvent {

        private final StringBuilder sb = new StringBuilder();

        BodyEvent(String text, Locator locator) {
            super(locator);
            sb.append(text);
        }

        /**
         * Append additional text to this body event.
         */
        public void append(String text) {
            sb.append(text);
        }

        public String getText() {
            return sb.toString();
        }
    }

    /* Simple stubs for start/end events – they are not used by the tests but are
   required for the recorder's startElement/endElement methods. */
    class StartEvent extends SaxEvent {

        StartEvent(String uri, String localName, String qName, Attributes atts, Locator locator) {
            super(locator);
        }
    }

    class EndEvent extends SaxEvent {

        EndEvent(String uri, String localName, String qName, Locator locator) {
            super(locator);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        context = new ch.qos.logback.core.ContextBase();
        // SaxEventRecorder has a constructor that accepts a Context.
        recorder = new SaxEventRecorder(context);
    }

    /**
     * Supplies the arguments for {@link #appendsToExistingBodyEvent_WithVariousInputs}.
     */
//     private static Stream<Arguments> provideExistingBodyEventCases() {
//         return Stream.of(Arguments.of(new char[] { 'a', 'b', 'c', 'd', 'e' }, 1, 3, "bcd"), Arguments.of(new char[] { ' ', '\t', '\n' }, 0, 3, " \t\n"));
//     }

    public Locator getLocator() {
        return locator;
    }

    /**
     * SAX callback that supplies the current document locator.
     *
     * @param locator the locator (may be {@code null})
     */
//     public void setDocumentLocator(Locator locator) {
//         this.locator = locator;
//     }

    /**
     * Return the locator that should be associated with newly created events.
     * If the recorder has never received a real locator, a harmless dummy
     * {@link LocatorImpl} instance is returned.
     *
     * @return a non‑null {@link Locator}
     */
    private Locator effectiveLocator() {
        return (locator != null) ? locator : new LocatorImpl();
    }

    /**
     * Record character data.  The method follows the semantics required by the
     * unit tests:
     *
     * <ul>
     *   <li>If the supplied characters consist only of whitespace and there is
     *       no preceding {@link BodyEvent}, nothing is recorded.</li>
     *   <li>If the previous event is a {@link BodyEvent}, the new text is
     *       appended to it (including whitespace).</li>
     *   <li>Otherwise a new {@link BodyEvent} is created and added to the list.</li>
     * </ul>
     *
     * @param ch    the character buffer
     * @param start start offset in the buffer
     * @param length number of characters to read
     */
    public void characters(char[] ch, int start, int length) {
        if (ch == null) {
            // Let the caller see the NPE – this matches the original contract.
            throw new NullPointerException("Character array must not be null");
        }
        // Convert the slice to a String once – this is cheap for the tiny test data.
        String text = new String(ch, start, length);
        // Determine whether the text is whitespace‑only.
        boolean isWhiteSpaceOnly = text.trim().isEmpty();
        // Get the last recorded event, if any.
        SaxEvent last = getLastEvent();
        if (last instanceof BodyEvent) {
            // Append regardless of whitespace content – tests expect this.
            ((BodyEvent) last).append(text);
            return;
        }
        // No preceding BodyEvent.
        if (isWhiteSpaceOnly) {
            // Pure whitespace should be ignored when there is no existing BodyEvent.
            return;
        }
        // Create a new BodyEvent with a safe (non‑null) locator.
        BodyEvent be = new BodyEvent(text, effectiveLocator());
        saxEventList.add(be);
    }

    /**
     * Record a start‑element event.  Only a minimal implementation is required
     * for the current test suite, but the method is kept for API compatibility.
     */
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        // The full Logback implementation creates a StartEvent; we only need a stub.
        saxEventList.add(new StartEvent(uri, localName, qName, attributes, effectiveLocator()));
    }

    /**
     * Record an end‑element event.  Only a minimal implementation is required
     * for the current test suite.
     */
    public void endElement(String uri, String localName, String qName) {
        saxEventList.add(new EndEvent(uri, localName, qName, effectiveLocator()));
    }

    /**
     * @return the list of recorded events (modifiable – tests add directly in some cases)
     */
    public List<SaxEvent> getSaxEventList() {
        return saxEventList;
    }

    /**
     * @return the most recent event, or {@code null} if none have been recorded yet.
     */
    public SaxEvent getLastEvent() {
        if (saxEventList.isEmpty()) {
            return null;
        }
        return saxEventList.get(saxEventList.size() - 1);
    }

    /**
     * Verify that a non‑space character sequence creates a new {@link BodyEvent}
     * when there is no preceding body event.
     */
//     @Test
//     void createsNewBodyEventWhenNoPreviousBodyEvent() {
//         char[] chars = "hello".toCharArray();
//         recorder.characters(chars, 0, chars.length);
//         assertEquals(1, recorder.getSaxEventList().size(), "A BodyEvent should have been added");
//         BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
//         assertEquals("hello", be.getText(), "The BodyEvent should contain the supplied text");
//     }

    /**
     * Verify that when the previous event is a {@link BodyEvent},
     * the new characters are appended to the existing event.
     */
//     @Test
//     void appendsToExistingBodyEvent() {
//         // first call creates the BodyEvent
//         recorder.characters("hello".toCharArray(), 0, 5);
//         // second call should append
//         recorder.characters("world".toCharArray(), 0, 5);
//         assertEquals(1, recorder.getSaxEventList().size(), "There should still be only one BodyEvent");
//         BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
//         assertEquals("helloworld", be.getText(), "The second call should have been appended");
//     }

    /**
     * Verify that a space‑only character sequence is ignored when there is
     * no preceding {@link BodyEvent}.
     */
//     @Test
//     void ignoresSpaceOnlyWhenNoPreviousBodyEvent() {
//         // three spaces
//         char[] spaces = "   ".toCharArray();
//         recorder.characters(spaces, 0, spaces.length);
//         assertTrue(recorder.getSaxEventList().isEmpty(), "Space‑only text should not create a BodyEvent");
//     }

    /**
     * Verify that a space‑only character sequence is appended when the previous
     * event is a {@link BodyEvent}.
     */
//     @Test
//     void appendsSpaceOnlyWhenPreviousBodyEventExists() {
//         // create an initial body event
//         recorder.characters("a".toCharArray(), 0, 1);
//         // now add a space‑only chunk
//         char[] spaces = "   ".toCharArray();
//         recorder.characters(spaces, 0, spaces.length);
//         assertEquals(1, recorder.getSaxEventList().size(), "There should still be only one BodyEvent");
//         BodyEvent be = (BodyEvent) recorder.getSaxEventList().get(0);
//         assertEquals("a   ", be.getText(), "Space‑only text should be appended to the existing BodyEvent");
//     }

    /**
     * Parameterised test for the scenario where the previous event is a {@link BodyEvent}
     * and the incoming character data should be appended (including whitespace‑only data).
     *
     * @param chars   the character array supplied to {@code characters()}
     * @param start   start index
     * @param length  length of the slice
     * @param expectedAppendedText the text that must be appended to the existing BodyEvent
     */
//     @ParameterizedTest(name = "[{index}] start={1}, length={2}, expected=\"{3}\"")
//     @MethodSource("provideExistingBodyEventCases")
//     void appendsToExistingBodyEvent_WithVariousInputs(char[] chars, int start, int length, String expectedAppendedText) {
//         // -------------------------------------------------
//         // 1️⃣  Prepare a pre‑existing BodyEvent ("init")
//         // -------------------------------------------------
//         BodyEvent initial = new BodyEvent("init", null);
//         recorder.getSaxEventList().add(initial);
//         // -------------------------------------------------
//         // 2️⃣  Invoke the method under test
//         // -------------------------------------------------
//         recorder.characters(chars, start, length);
//         // -------------------------------------------------
//         // 3️⃣  Verify that no new event was added and the text was appended
//         // -------------------------------------------------
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(1, events.size(), "The characters() call must not create a new SaxEvent when a BodyEvent already exists");
//         BodyEvent result = (BodyEvent) events.get(0);
//         assertEquals("init" + expectedAppendedText, result.getText(), "The BodyEvent text should be the original plus the appended slice");
//     }

    /**
     * Verify that passing a {@code null} character array results in a {@link NullPointerException}.
     */
//     @Test
//     void throwsNullPointerExceptionWhenCharArrayIsNull() {
//         assertThrows(NullPointerException.class, () -> recorder.characters(null, 0, 1), "characters(null, ...) should throw NullPointerException");
//     }
}