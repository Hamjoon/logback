package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_endElement_Test {

    private static final String NS_URI = "http://example.org/ns";

    private static final String LOCAL_NAME = "testElement";

    private static final String Q_NAME = "ns:testElement";

    private Context context;

    @Mock
    private ElementPath elementPathMock;

    @Mock
    private Locator locatorMock;

    // will be a spy
    private SaxEventRecorder recorder;

    /**
     * May be {@code null} when the recorder has no locator.
     */
    private Locator locator; // not final – will be stubbed via spy

    @BeforeEach
    void setupBeforeEach() {
        // Real context – required by ContextAwareImpl inside the recorder.
        context = new ContextBase();
        // Create a real recorder but inject the mocked ElementPath.
        SaxEventRecorder realRecorder = new SaxEventRecorder(context, elementPathMock);
        // Spy on the recorder so we can stub the protected method.
        recorder = Mockito.spy(realRecorder);
        // Stub getLocator() to return a mock Locator (used only for constructing EndEvent).
        doReturn(locatorMock).when(recorder).getLocator();
    }

    private static java.util.stream.Stream<Arguments> nullArgumentProvider() {
        return java.util.stream.Stream.of(
                Arguments.of(null, "someTag", "someTag"),
                Arguments.of("http://example.com", null, "fallbackTag"),
                Arguments.of("", "", null),
                Arguments.of(null, null, null)
        );
    }

    /**
     * Return the {@link Locator} associated with this event, or {@code null}
     * if none was supplied.
     *
     * @return the stored locator (may be {@code null})
     */
    public Locator getLocator() {
        return locator;
    }

    @Test
    void endElementAddsEndEventAndPopsPathWhenNotIgnored() {
        // Arrange: shouldIgnoreForElementPath returns false → pop() must be called.
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act
        recorder.endElement(NS_URI, LOCAL_NAME, Q_NAME);
        // Assert: an EndEvent is added.
        assertEquals(1, recorder.getSaxEventList().size(), "Exactly one event should have been recorded");
        SaxEvent recorded = recorder.getSaxEventList().get(0);
        assertTrue(recorded instanceof EndEvent, "Recorded event should be an EndEvent");
        EndEvent endEvent = (EndEvent) recorded;
        assertEquals(NS_URI, endEvent.getNamespaceURI());
        assertEquals(LOCAL_NAME, endEvent.getLocalName());
        assertEquals(Q_NAME, endEvent.getQName());
        assertSame(locatorMock, endEvent.getLocator(), "Locator passed to EndEvent should be the mocked one");
        // Verify that elementPath.pop() was invoked once.
        verify(elementPathMock, times(1)).pop();
    }

    @Test
    void endElementAddsEndEventAndDoesNotPopWhenIgnored() {
        // Arrange: shouldIgnoreForElementPath returns true → pop() must NOT be called.
        doReturn(true).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act
        recorder.endElement(NS_URI, LOCAL_NAME, Q_NAME);
        // Assert: an EndEvent is still added.
        assertEquals(1, recorder.getSaxEventList().size(), "Exactly one event should have been recorded even when ignored");
        assertTrue(recorder.getSaxEventList().get(0) instanceof EndEvent, "Recorded event should be an EndEvent");
        // Verify that elementPath.pop() was NOT invoked.
        verify(elementPathMock, never()).pop();
    }

    @Test
    void endElementUsesCorrectTagNameForIgnoreDecision() {
        // Arrange: capture the tag name passed to shouldIgnoreForElementPath.
        // The tag name is derived by SaxEventRecorder#getTagName(localName, qName).
        // For this test we use distinct localName and qName to ensure the logic works.
        String distinctLocal = "localOnly";
        String distinctQName = "prefix:localOnly";
        // Stub the protected method to capture its argument.
        doAnswer(invocation -> {
            String tagName = invocation.getArgument(0);
            // The expected tag name is the result of getTagName(distinctLocal, distinctQName).
            // According to the implementation in SaxEventRecorder (not shown here),
            // it prefers localName if non‑empty, otherwise qName.
            assertEquals(distinctLocal, tagName, "Tag name used for ignore decision should be the local name when present");
            // continue with normal flow
            return false;
        }).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act
        recorder.endElement(NS_URI, distinctLocal, distinctQName);
        // No additional assertions needed; the above lambda validates the tag name.
    }

    @Test
    void endElementUsesQNameWhenLocalNameIsEmpty() {
        // Arrange: localName empty, qName non‑empty.
        String emptyLocal = "";
        String fallbackQName = "fallbackTag";
        // Capture the argument passed to shouldIgnoreForElementPath.
        ArgumentCaptor<String> tagCaptor = ArgumentCaptor.forClass(String.class);
        doReturn(false).when(recorder).shouldIgnoreForElementPath(tagCaptor.capture());
        recorder.endElement("", emptyLocal, fallbackQName);
        // Verify that the tag name used for the ignore decision equals qName.
        assertEquals(fallbackQName, tagCaptor.getValue(), "When localName is empty, getTagName should return qName");
        // Normal side‑effects still apply.
        assertEquals(1, recorder.getSaxEventList().size());
        verify(elementPathMock, times(1)).pop();
    }

    @Test
    void endElementAddsEventWithNullLocatorWhenRecorderHasNoLocator() {
        // Stub getLocator() to return null.
        doReturn(null).when(recorder).getLocator();
        recorder.endElement("urn:test", "testTag", "testTag");
        assertEquals(1, recorder.getSaxEventList().size());
        SaxEvent ev = recorder.getSaxEventList().get(0);
        assertTrue(ev instanceof EndEvent);
        assertNull(((EndEvent) ev).getLocator(), "Locator should be null when recorder.getLocator() returns null");
    }

    @Test
    void endElementUsesLocalNameWhenPresentAndDoesNotIgnore() {
        String ns = "http://example.com/ns";
        String local = "realTag";
        String qname = "ignoredQname";
        // Ensure shouldIgnoreForElementPath receives the local name and returns false.
        ArgumentCaptor<String> tagCaptor = ArgumentCaptor.forClass(String.class);
        doReturn(false).when(recorder).shouldIgnoreForElementPath(tagCaptor.capture());
        recorder.endElement(ns, local, qname);
        assertEquals(local, tagCaptor.getValue(), "When localName is non‑empty, getTagName should return it");
        // Verify event fields.
        EndEvent ee = (EndEvent) recorder.getSaxEventList().get(0);
        assertEquals(ns, ee.getNamespaceURI());
        assertEquals(local, ee.getLocalName());
        assertEquals(qname, ee.getQName());
        // pop must be called.
        verify(elementPathMock, times(1)).pop();
    }

    @Test
    void endElementUsesLocalNameWhenPresentAndIgnores() {
        String local = "ignoreMe";
        String qname = "ignoreMeQ";
        doReturn(true).when(recorder).shouldIgnoreForElementPath(anyString());
        recorder.endElement("", local, qname);
        // Verify that the stored tag name (used internally) is the local name.
        // We cannot directly read it, but we can assert pop was NOT called.
        verify(elementPathMock, never()).pop();
        EndEvent ee = (EndEvent) recorder.getSaxEventList().get(0);
        assertEquals(local, ee.getLocalName());
        assertEquals(qname, ee.getQName());
    }

    @Test
    void multipleEndElementCallsProduceOrderedEvents() {
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // First call
        recorder.endElement("ns1", "first", "first");
        // Second call
        recorder.endElement("ns2", "second", "second");
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size(), "Two events should be recorded");
        EndEvent first = (EndEvent) events.get(0);
        EndEvent second = (EndEvent) events.get(1);
        assertEquals("ns1", first.getNamespaceURI());
        assertEquals("first", first.getLocalName());
        assertEquals("first", first.getQName());
        assertEquals("ns2", second.getNamespaceURI());
        assertEquals("second", second.getLocalName());
        assertEquals("second", second.getQName());
        // Both events should have the same locator (the mock we set up).
        assertSame(locatorMock, first.getLocator());
        assertSame(locatorMock, second.getLocator());
    }

    @Test
    void getLastEventReturnsMostRecentEndEvent() {
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        recorder.endElement("urn:example", "lastTag", "lastTag");
        SaxEvent last = recorder.getLastEvent();
        assertNotNull(last, "getLastEvent should not return null after an event");
        assertTrue(last instanceof EndEvent, "The last event should be an EndEvent");
        EndEvent ee = (EndEvent) last;
        assertEquals("urn:example", ee.getNamespaceURI());
        assertEquals("lastTag", ee.getLocalName());
        assertEquals("lastTag", ee.getQName());
    }

    @Test
    void popOnEmptyElementPathDoesNotThrow() {
        // elementPathMock.pop() does nothing (default for a mock).
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // No exception expected.
        assertDoesNotThrow(() -> recorder.endElement("", "lonelyTag", "lonelyTag"));
        // Verify pop was called once (even though the underlying stack is empty).
        verify(elementPathMock, times(1)).pop();
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void endElementNullArgumentsThrowNPE(String ns, String local, String qname) {
        // The recorder's getLocator() is irrelevant for this test.
        assertThrows(NullPointerException.class,
                () -> recorder.endElement(ns, local, qname),
                "Null argument should cause NullPointerException");
    }

    @Test
    void shouldIgnoreForElementPathRuntimeExceptionPropagates() {
        doThrow(new RuntimeException("boom")).when(recorder).shouldIgnoreForElementPath(anyString());
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> recorder.endElement("urn:test", "testTag", "testTag"),
                "RuntimeException from shouldIgnoreForElementPath should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void elementPathPopIllegalStateExceptionPropagates() {
        // shouldIgnoreForElementPath returns false so pop() will be invoked.
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Configure the mock to throw.
        doThrow(new IllegalStateException("pop failed")).when(elementPathMock).pop();
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> recorder.endElement("", "someTag", "someTag"),
                "IllegalStateException from elementPath.pop should propagate");
        assertEquals("pop failed", ex.getMessage());
    }
}