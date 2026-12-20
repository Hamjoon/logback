package ch.qos.logback.core.joran.event;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SaxEventRecorder#startElement(String, String, String, Attributes)}.
 */
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_startElement_Test {

    private ContextBase context;

    private ElementPath realElementPath;

    private ElementPath elementPathSpy;

    private SaxEventRecorder recorder;

    @Mock
    private Attributes mockAttributes;

    @Mock
    private Locator mockLocator;

    /**
     * Internal mutable list that holds the element names.
     */
    private final List<String> path = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // fresh context for each test
        context = new ContextBase();
        // a real ElementPath that we can spy on – we want to verify push() calls.
        realElementPath = new ElementPath();
        elementPathSpy = Mockito.spy(realElementPath);
        // recorder under test – the constructor that receives a Context and an ElementPath.
        recorder = new SaxEventRecorder(context, elementPathSpy);
        // ensure the recorder uses the mocked locator when needed
        recorder.setDocumentLocator(mockLocator);
    }

    /**
     * Returns the internal list of events recorded by the recorder.
     */
    private List<SaxEvent> getEvents() {
        return recorder.getSaxEventList();
    }

    /**
     * Returns the last event recorded (convenient wrapper around {@link SaxEventRecorder#getLastEvent()}).
     */
    private SaxEvent getLastEvent() {
        return recorder.getLastEvent();
    }

    private static Stream<Arguments> provideTagResolutionData() {
        return Stream.of(
                // localName present – should be preferred over qName
                Arguments.of("", "myLocalName", "myQnameIgnored", "myLocalName"),
                // both localName and qName empty – qName should be used
                Arguments.of("", "", "myQnameOnly", "myQnameOnly")
        );
    }

    /**
     * Pushes a new element name onto the path.
     */
    public void push(String element) {
        path.add(element);
    }

    /**
     * Pops the last element name from the path (no‑op if empty).
     */
    public void pop() {
        if (!path.isEmpty()) {
            path.remove(path.size() - 1);
        }
    }

    /**
     * Returns a **copy** of the internal path list.  The test suite uses reflection
     * to call this method (if it is public) or to access the private {@code path}
     * field directly.
     */
    public List<String> getCopyOfPath() {
        return new ArrayList<>(path);
    }

    @Test
    void startElementAddsStartEventAndPushesTagWhenNotIgnored() {
        // GIVEN
        String namespaceURI = "";
        String localName = "myTag";
        // qName empty – getTagName should fall back to localName
        String qName = "";
        // empty attributes
        when(mockAttributes.getLength()).thenReturn(0);
        // WHEN
        recorder.startElement(namespaceURI, localName, qName, mockAttributes);
        // THEN
        // 1. The element name should have been pushed onto the element path.
        verify(elementPathSpy, times(1)).push("myTag");
        // 2. Exactly one event should be recorded.
        List<SaxEvent> events = getEvents();
        assertEquals(1, events.size(), "Exactly one event must be recorded");
        // 3. The recorded event must be a StartEvent and must contain the same attributes.
        SaxEvent event = events.get(0);
        assertTrue(event instanceof StartEvent, "Recorded event should be a StartEvent");
        StartEvent startEvent = (StartEvent) event;
        assertEquals(namespaceURI, startEvent.getNamespaceURI());
        assertEquals(localName, startEvent.getLocalName());
        assertEquals(qName, startEvent.getQName());
        assertSame(mockAttributes, startEvent.getAttributes(),
                "Attributes instance must be the same as supplied");
    }

    @Test
    void startElementDoesNotPushWhenTagIsIgnored() {
        // GIVEN
        // Create a recorder that pretends to ignore the tag "ignoreMe".
        SaxEventRecorder recorderIgnoring = new SaxEventRecorder(context, elementPathSpy) {
            @Override
            protected boolean shouldIgnoreForElementPath(String tagName) {
                return "ignoreMe".equals(tagName);
            }
        };
        String namespaceURI = "";
        String localName = "ignoreMe";
        String qName = "";
        when(mockAttributes.getLength()).thenReturn(0);
        // WHEN
        recorderIgnoring.startElement(namespaceURI, localName, qName, mockAttributes);
        // THEN
        // No push should have happened because the tag is ignored.
        verify(elementPathSpy, never()).push(anyString());
        // An event is still recorded (the recorder records events regardless of the ignore flag).
        List<SaxEvent> events = recorderIgnoring.getSaxEventList();
        assertEquals(1, events.size(),
                "A StartEvent must still be recorded even when the tag is ignored");
        assertTrue(events.get(0) instanceof StartEvent,
                "The recorded event should be a StartEvent");
    }

    @ParameterizedTest(name = "[{index}] localName=''{0}'', qName=''{1}'', expectedTag=''{3}''")
    @MethodSource("provideTagResolutionData")
    void startElementTagNameResolution(String namespaceURI,
                                       String localName,
                                       String qName,
                                       String expectedTag) throws Exception {
        // GIVEN
        when(mockAttributes.getLength()).thenReturn(0);
        // WHEN
        recorder.startElement(namespaceURI, localName, qName, mockAttributes);
        // THEN
        // Verify that the computed tag name was pushed onto the element path.
        verify(elementPathSpy, times(1)).push(expectedTag);
        // Retrieve the recorded StartEvent.
        StartEvent event = (StartEvent) getLastEvent();
        // Using reflection, obtain the (private) ElementPath stored inside the StartEvent.
        Field epField = StartEvent.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        ElementPath duplicatedPath = (ElementPath) epField.get(event);
        assertNotNull(duplicatedPath, "StartEvent should contain a duplicated ElementPath");
        // Obtain the list of path elements from the ElementPath.
        List<String> pathElements = extractPathElements(duplicatedPath);
        // The duplicated path should contain exactly the expected tag as its last element.
        assertEquals(1, pathElements.size(),
                "Duplicated path should contain a single element when starting from an empty path");
        assertEquals(expectedTag, pathElements.get(0),
                "Duplicated path's element should match the resolved tag name");
    }

    @Test
    void startElementCapturesLocatorCorrectly() {
        // GIVEN
        String namespaceURI = "";
        String localName = "tag";
        String qName = "tag";
        when(mockAttributes.getLength()).thenReturn(0);
        // The recorder already has mockLocator set via @BeforeEach.
        // WHEN
        recorder.startElement(namespaceURI, localName, qName, mockAttributes);
        // THEN
        StartEvent event = (StartEvent) getLastEvent();
        assertSame(mockLocator, event.getLocator(),
                "The StartEvent must hold the same Locator that was supplied via setDocumentLocator");
    }

    @Test
    void startElementHandlesNullAttributesGracefully() {
        // GIVEN
        String namespaceURI = "";
        String localName = "tag";
        String qName = "tag";
        // simulate parser passing null
        Attributes nullAttrs = null;
        // WHEN
        assertDoesNotThrow(() -> recorder.startElement(namespaceURI, localName, qName, nullAttrs),
                "startElement should not throw when Attributes is null");
        // THEN
        List<SaxEvent> events = getEvents();
        assertEquals(1, events.size(), "An event must still be recorded");
        StartEvent event = (StartEvent) events.get(0);
        assertNull(event.getAttributes(),
                "The StartEvent should store a null Attributes reference");
    }

    @Test
    void startElementHandlesEmptyNamespaceURI() {
        // GIVEN
        String namespaceURI = "";
        String localName = "tag";
        String qName = "tag";
        when(mockAttributes.getLength()).thenReturn(0);
        // WHEN
        recorder.startElement(namespaceURI, localName, qName, mockAttributes);
        // THEN
        verify(elementPathSpy, times(1)).push("tag");
        StartEvent event = (StartEvent) getLastEvent();
        assertEquals("", event.getNamespaceURI(),
                "The StartEvent must record the empty namespace URI exactly as supplied");
    }

    @Test
    void startElementThrowsNullPointerExceptionWhenBothLocalNameAndQNameAreNull() {
        // GIVEN
        String namespaceURI = "http://example.com/ns";
        String localName = null;
        String qName = null;
        when(mockAttributes.getLength()).thenReturn(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> recorder.startElement(namespaceURI, localName, qName, mockAttributes),
                "When both localName and qName are null, a NullPointerException is expected");
    }

    /**
     * Helper that extracts the list of path elements from an {@link ElementPath}.
     * It first tries to invoke a public {@code getCopyOfPath()} method; if that
     * method does not exist, it falls back to accessing a private {@code path}
     * field via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<String> extractPathElements(ElementPath ep) {
        try {
            // Preferred: a public method (available in newer Logback versions)
            Method m = ElementPath.class.getMethod("getCopyOfPath");
            return (List<String>) m.invoke(ep);
        } catch (NoSuchMethodException e) {
            // Older versions expose the internal list via a private field named "path"
            try {
                Field f = ElementPath.class.getDeclaredField("path");
                f.setAccessible(true);
                return (List<String>) f.get(ep);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to extract path elements from ElementPath", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to extract path elements from ElementPath", e);
        }
    }

    /**
     * For debugging purposes.
     */
    @Override
    public String toString() {
        return path.toString();
    }
}