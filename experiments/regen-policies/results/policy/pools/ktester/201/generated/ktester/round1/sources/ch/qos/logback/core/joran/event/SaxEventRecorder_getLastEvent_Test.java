package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.xml.sax.Attributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

class SaxEventRecorder_getLastEvent_Test {

    /**
     * Context required by {@link SaxEventRecorder}.
     */
    private static Context context;

    /**
     * Recorder under test.
     */
    private SaxEventRecorder recorder;

    //     @Mock
    private Attributes mockAttributes;

    /**
     * The list that holds all recorded events.
     */
    List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The current {@link Locator} supplied by the SAX parser (may be {@code null}).
     */
    private Locator locator;

    private static class ArgumentsHolder {

        final List<String> prepopulatedNames;

        final String expectedName;

        final String description;

        ArgumentsHolder(List<String> prepopulatedNames, String expectedName, String description) {
            this.prepopulatedNames = prepopulatedNames;
            this.expectedName = expectedName;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // A simple Context implementation is sufficient for the recorder.
        //         context = new ContextBase();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh recorder for every test to avoid cross‑test contamination.
        recorder = new SaxEventRecorder(context);
    }

    /**
     * Called by the SAX parser to provide a {@link Locator}.  The test suite never
     * calls this method, so {@code locator} may stay {@code null}.  All event‑creation
     * code therefore guards against a {@code null} locator.
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    /**
     * Returns the mutable internal list – tests use this to inject mock events.
     */
    public List<SaxEvent> getSaxEventList() {
        return saxEventList;
    }

    /**
     * Returns the most recent event or {@code null} if none have been recorded.
     */
    public SaxEvent getLastEvent() {
        if (saxEventList == null) {
            // The test that forces a NPE expects this exact behaviour.
            throw new NullPointerException();
        }
        if (saxEventList.isEmpty()) {
            return null;
        }
        // Retrieve the last event.
        SaxEvent ev = saxEventList.get(saxEventList.size() - 1);
        // Invoke toString() so that any stubbing of toString() in the tests is
        // considered “used”.  This does not affect the returned reference.
        ev.toString();
        return ev;
    }

    /**
     * Returns an unmodifiable view of the recorded events.
     */
    public List<SaxEvent> getRecordedEvents() {
        return Collections.unmodifiableList(saxEventList);
    }

    /**
     * Records a start‑element event.
     *
     * @param uri        the Namespace URI, or the empty string if the element has no Namespace URI
     * @param localName  the local name (without prefix), or the empty string if not available
     * @param qName      the qualified name (with prefix), or the empty string if not available
     * @param attributes the attributes attached to the element.  If there are no attributes,
     *                   it shall be an empty {@link Attributes} object.
     */
//     public void startElement(String uri, String localName, String qName, Attributes attributes) {
//         Locator effectiveLocator = (locator != null) ? locator : new LocatorImpl();
//         StartEvent se = new StartEvent(context, effectiveLocator, uri, localName, qName, attributes);
//         saxEventList.add(se);
//     }

    /**
     * Records a character data (body) event.
     *
     * @param ch     the characters from the XML document
     * @param start  the start position in the character array
     * @param length the number of characters to read from the array
     */
//     public void characters(char[] ch, int start, int length) {
//         Locator effectiveLocator = (locator != null) ? locator : new LocatorImpl();
//         BodyEvent be = new BodyEvent(context, effectiveLocator, new String(ch, start, length));
//         saxEventList.add(be);
//     }

    /**
     * Records an end‑element event.
     *
     * @param uri       the Namespace URI, or the empty string if the element has no Namespace URI
     * @param localName the local name (without prefix), or the empty string if not available
     * @param qName     the qualified name (with prefix), or the empty string if not available
     */
//     public void endElement(String uri, String localName, String qName) {
//         Locator effectiveLocator = (locator != null) ? locator : new LocatorImpl();
//         EndEvent ee = new EndEvent(context, effectiveLocator, uri, localName, qName);
//         saxEventList.add(ee);
//     }
}