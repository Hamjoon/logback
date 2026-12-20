package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_startElement_Test {

    private static final String NS_URI = "http://example.org/ns";

    private ContextBase context;

    private TestRecorder recorder;

    @Mock
    private Attributes mockAttributes;

    /**
     * Concrete subclass that lets the test decide whether a tag should be ignored.
     */
    private static class TestRecorder extends SaxEventRecorder {

        private final boolean ignoreTag;

        TestRecorder(ContextBase context, boolean ignoreTag) {
            super(context);
            this.ignoreTag = ignoreTag;
        }

        @Override
        protected boolean shouldIgnoreForElementPath(String tagName) {
            return ignoreTag;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // default recorder (does not ignore)
        recorder = new TestRecorder(context, false);
    }

    @AfterEach
    void teardownAfterEach() {
        recorder = null;
    }

    /**
     * Returns the last recorded {@link SaxEvent} cast to {@link StartEvent}.
     */
    private static StartEvent lastStartEvent(SaxEventRecorder r) {
        SaxEvent ev = r.getLastEvent();
        assertNotNull(ev, "Recorder should have at least one event");
        assertTrue(ev instanceof StartEvent, "Recorded event must be a StartEvent");
        return (StartEvent) ev;
    }

    /**
     * Convenience to set a mock {@link Locator} on the recorder.
     */
    private static void setMockLocator(SaxEventRecorder r, int line, int column) {
        Locator locator = mock(Locator.class);
        when(locator.getLineNumber()).thenReturn(line);
        when(locator.getColumnNumber()).thenReturn(column);
        r.setDocumentLocator(locator);
    }

    /**
     * Reflectively null‑out the internal {@link ElementPath}. Used for the
     *  “null elementPath” exceptional test.
     */
    private static void nullifyElementPath(SaxEventRecorder r) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("elementPath");
        f.setAccessible(true);
        f.set(r, null);
    }

    /**
     * Parameter source for simple push / ignore scenarios.
     */
    private static Stream<Arguments> pushIgnoreProvider() {
        return Stream.of(// push case
        Arguments.of("http://example.com/ns", "testTag", "testTag", false, List.of("testTag")), // ignore case
        Arguments.of("http://example.com/ns", "ignoreMe", "ignoreMe", true, List.of()));
    }

    @Test
    void startElementPushesTagAndCreatesStartEvent() {
        // given
        String localName = "";
        String qName = "testTag";
        // when
        recorder.startElement(NS_URI, localName, qName, mockAttributes);
        // then
        assertEquals(1, recorder.getSaxEventList().size(), "One event should have been recorded");
        assertEquals(1, recorder.elementPath.size(), "ElementPath should contain the pushed tag");
        assertEquals("testTag", recorder.elementPath.get(0), "ElementPath entry must be the tag name");
        StartEvent ev = lastStartEvent(recorder);
        List<String> pathFromEvent = extractPathFromStartEvent(ev);
        assertNotNull(pathFromEvent, "StartEvent must contain a non‑null ElementPath");
        assertEquals(1, pathFromEvent.size(), "Path stored in event must have one element");
        assertEquals("testTag", pathFromEvent.get(0), "Path element must be the pushed tag");
    }

    @Test
    void startElementIgnoresTagWhenShouldIgnoreReturnsTrue() {
        // given – a recorder that ignores every tag
        recorder = new TestRecorder(context, true);
        String qName = "ignoredTag";
        // when
        recorder.startElement(NS_URI, "", qName, mockAttributes);
        // then
        assertEquals(1, recorder.getSaxEventList().size(), "One event should have been recorded");
        assertEquals(0, recorder.elementPath.size(), "ElementPath must stay unchanged when ignored");
        StartEvent ev = lastStartEvent(recorder);
        List<String> pathFromEvent = extractPathFromStartEvent(ev);
        assertNotNull(pathFromEvent, "StartEvent must contain a non‑null ElementPath");
        assertEquals(0, pathFromEvent.size(), "Path stored in event must be empty when tag is ignored");
    }

    @Test
    void getTagNamePrefersLocalNameWhenPresent() {
        String localName = "localTag";
        String qName = "qNameTag";
        recorder.startElement(NS_URI, localName, qName, mockAttributes);
        StartEvent startEvent = (StartEvent) recorder.getLastEvent();
        List<String> pathFromEvent = extractPathFromStartEvent(startEvent);
        assertEquals(1, pathFromEvent.size(), "Path should contain one element");
        assertEquals("localTag", pathFromEvent.get(0), "Local name should be used as tag name");
    }

    @Test
    void getTagNameFallsBackToQNameWhenLocalNameEmpty() {
        // given
        String localName = "";
        String qName = "fallbackTag";
        // when
        recorder.startElement(NS_URI, localName, qName, mockAttributes);
        // then
        assertEquals(1, recorder.elementPath.size(), "ElementPath should contain one element");
        assertEquals("fallbackTag", recorder.elementPath.get(0), "QName must be used when localName is empty");
    }

    @Test
    void startElementPassesAttributesUnmodified() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        recorder.startElement(NS_URI, "tagWithAttr", "tagWithAttr", attrs);
        assertEquals(1, recorder.getSaxEventList().size(), "One event should be recorded");
        StartEvent ev = lastStartEvent(recorder);
        assertSame(attrs, ev.getAttributes(), "The same Attributes instance must be stored in the StartEvent");
        // sanity check on the attribute content
        assertEquals(1, ev.getAttributes().getLength(), "Attributes should contain exactly one entry");
        assertEquals("attr", ev.getAttributes().getLocalName(0));
        assertEquals("value", ev.getAttributes().getValue(0));
    }

    @Test
    void nestedElementsProduceGrowingElementPath() {
        // first (parent) element
        recorder.startElement(NS_URI, "parent", "parent", mockAttributes);
        assertEquals(1, recorder.elementPath.size(), "After first startElement path size must be 1");
        assertEquals("parent", recorder.elementPath.get(0));
        StartEvent parentEvent = lastStartEvent(recorder);
        List<String> parentPath = extractPathFromStartEvent(parentEvent);
        assertEquals(1, parentPath.size());
        assertEquals("parent", parentPath.get(0));
        // second (child) element
        recorder.startElement(NS_URI, "child", "child", mockAttributes);
        assertEquals(2, recorder.elementPath.size(), "After second startElement path size must be 2");
        assertEquals("parent", recorder.elementPath.get(0));
        assertEquals("child", recorder.elementPath.get(1));
        StartEvent childEvent = (StartEvent) recorder.getSaxEventList().get(1);
        List<String> childPath = extractPathFromStartEvent(childEvent);
        assertEquals(2, childPath.size(), "Child StartEvent must capture both parent and child");
        assertEquals("parent", childPath.get(0));
        assertEquals("child", childPath.get(1));
    }

    @Test
    void startElementCapturesLocatorFromHandler() {
        // given a locator that reports line 10, column 5
        setMockLocator(recorder, 10, 5);
        recorder.startElement("", "", "locTag", mockAttributes);
        StartEvent ev = lastStartEvent(recorder);
        Locator evLocator = ev.getLocator();
        assertNotNull(evLocator, "StartEvent must contain a Locator");
        assertEquals(10, evLocator.getLineNumber(), "Locator line number must be propagated");
        assertEquals(5, evLocator.getColumnNumber(), "Locator column number must be propagated");
    }

    @Test
    void startElementAcceptsNullNamespaceUri() {
        recorder.startElement(null, "nullNsTag", "nullNsTag", mockAttributes);
        assertEquals(1, recorder.elementPath.size(), "Path must contain the tag even when namespace is null");
        assertEquals("nullNsTag", recorder.elementPath.get(0));
        StartEvent ev = lastStartEvent(recorder);
        assertNull(ev.getNamespaceURI(), "StartEvent must store the null namespace URI");
    }

    @Test
    void startElementWithEmptyTagName() {
        // both localName and qName are empty strings
        recorder.startElement("", "", "", mockAttributes);
        assertEquals(1, recorder.elementPath.size(), "Path should contain one entry (empty string)");
        assertEquals("", recorder.elementPath.get(0), "The stored tag name must be the empty string");
        StartEvent ev = lastStartEvent(recorder);
        List<String> path = extractPathFromStartEvent(ev);
        assertEquals(1, path.size());
        assertEquals("", path.get(0), "Event path must also contain the empty string");
    }

    @Test
    void startElementThrowsNPEWhenLocalNameAndQNameAreNull() {
        assertThrows(NullPointerException.class, () -> recorder.startElement("", null, null, mockAttributes), "Both localName and qName null should cause NPE");
    }

    @Test
    void startElementThrowsNPEWhenLocalNameNullButQNamePresent() {
        // The implementation of getTagName first checks localName; a null localName
        // leads to NPE before it can fall back to qName.
        assertThrows(NullPointerException.class, () -> recorder.startElement("", null, "fallbackTag", mockAttributes));
    }

    @Test
    void startElementThrowsNPEWhenAttributesIsNull() {
        assertThrows(NullPointerException.class, () -> recorder.startElement("", "tag", "tag", null));
    }

    @Test
    void startElementThrowsNPEWhenElementPathIsNull() throws Exception {
        nullifyElementPath(recorder);
        assertThrows(NullPointerException.class, () -> recorder.startElement("", "tag", "tag", mockAttributes));
    }

    @ParameterizedTest(name = "[{index}] ignore={3}, expectedPath={4}")
    @MethodSource("pushIgnoreProvider")
    void startElementPushOrIgnoreParameterized(String ns, String local, String qName, boolean ignoreFlag, List<String> expectedPath) {
        recorder = new TestRecorder(context, ignoreFlag);
        recorder.startElement(ns, local, qName, mockAttributes);
        assertEquals(1, recorder.getSaxEventList().size());
        assertEquals(expectedPath.size(), recorder.elementPath.size(), "ElementPath size must match expectation");
        // Cast elementPath to a raw List to satisfy generic inference.
        assertEquals(expectedPath, new ArrayList<>((List<String>) recorder.elementPath), "ElementPath content must match expectation");
        StartEvent ev = lastStartEvent(recorder);
        List<String> eventPath = extractPathFromStartEvent(ev);
        assertEquals(expectedPath, eventPath, "StartEvent must capture the same path snapshot");
    }

    /**
     * Helper that extracts the element path stored inside a {@link StartEvent}
     * via reflection. The actual Logback version used in the kata may not expose
     * a public getter.
     */
    @SuppressWarnings("unchecked")
    private static List<String> extractPathFromStartEvent(StartEvent ev) {
        try {
            Field f = StartEvent.class.getDeclaredField("elementPath");
            f.setAccessible(true);
            Object pathObj = f.get(ev);
            // If the object already implements List we can return it directly.
            if (pathObj instanceof List) {
                return (List<String>) pathObj;
            }
            // Otherwise try an 'asList' method (some versions expose it).
            try {
                Method asList = pathObj.getClass().getMethod("asList");
                return (List<String>) asList.invoke(pathObj);
            } catch (NoSuchMethodException ignored) {
                // fall‑through
            }
            // Fallback: create a new list from the iterator.
            List<String> copy = new ArrayList<>();
            for (Object o : (Iterable<?>) pathObj) {
                copy.add((String) o);
            }
            return copy;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
