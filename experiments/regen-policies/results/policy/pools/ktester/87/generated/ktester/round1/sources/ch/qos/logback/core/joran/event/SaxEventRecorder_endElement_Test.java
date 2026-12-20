package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import java.util.List;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import org.mockito.*;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;

// static imports for assertions and Mockito helpers
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_endElement_Test {

    /**
     * A real {@link Context} required by the recorder constructor.
     */
    private Context context;

    /**
     * Mocked {@link ElementPath} so that we can verify {@code pop()} invocations.
     */
    @Mock
    private ElementPath mockElementPath;

    /**
     * The recorder under test – created as a spy so that we can stub protected methods.
     */
    private SaxEventRecorder recorder;

    /**
     * List that holds all recorded SAX events.
     */
    final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The {@link ElementPath} that keeps track of the current element hierarchy.
     */
    final ElementPath elementPath;

    /**
     * The current {@link Locator}; may be {@code null}.
     */
    private Locator locator;

    /**
     * Simple holder for the parameters used by the parameterised test.
     */
    private static class EndElementInput {

        final String namespaceURI;

        final String localName;

        final String qName;

        EndElementInput(String namespaceURI, String localName, String qName) {
            this.namespaceURI = namespaceURI;
            this.localName = localName;
            this.qName = qName;
        }
    }

    /**
     * Base class for all recorded SAX events.
     */
    class SaxEvent {

        /**
         * May be {@code null}.
         */
        final Locator locator;

        final String namespaceURI;

        final String localName;

        final String qName;

        /**
         * Constructs a new {@link SaxEvent}.
         *
         * @param locator      the locator supplied by the parser (may be {@code null})
         * @param namespaceURI the namespace URI
         * @param localName    the local name
         * @param qName        the qualified name
         */
        SaxEvent(Locator locator, String namespaceURI, String localName, String qName) {
            // The original Logback code copied the locator; we keep the same behaviour
            // but guard against a {@code null} argument.
            if (locator != null) {
                LocatorImpl copy = new LocatorImpl(locator);
                this.locator = copy;
            } else {
                this.locator = null;
            }
            this.namespaceURI = namespaceURI;
            this.localName = localName;
            this.qName = qName;
        }
    }

    /**
     * Event representing the end of an element.
     */
    class EndEvent extends SaxEvent {

        EndEvent(Locator locator, String namespaceURI, String localName, String qName) {
            super(locator, namespaceURI, localName, qName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // real context – no side‑effects
        context = new ContextBase();
        // Build a recorder with the mocked ElementPath and then spy on it.
        SaxEventRecorder rawRecorder = new SaxEventRecorder(context, mockElementPath);
        recorder = Mockito.spy(rawRecorder);
    }

    /**
     * Retrieves a (possibly private) field value via reflection.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<EndElementInput> provideStandardInputs() {
        return Stream.of(
                new EndElementInput("http://example.com/ns", "testTag", ""),
                new EndElementInput("", "", "fallbackTag")
        );
    }

    /**
     * Called by the SAX parser to give the recorder a {@link Locator}.
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    /**
     * Handles an {@code endElement} SAX event.
     *
     * @param namespaceURI the namespace URI of the element
     * @param localName    the local name (may be empty)
     * @param qName        the qualified name (may be empty)
     */
    public void endElement(String namespaceURI, String localName, String qName) {
        // Resolve the tag name – the original Logback code does the same.
        String tag = getTagName(localName, qName);
        // The tests expect a NPE when the resolved tag is {@code null}.
        if (tag == null) {
            throw new NullPointerException("Both localName and qName are null");
        }
        // Determine whether the element should be ignored.
        boolean ignore = shouldIgnoreForElementPath(tag);
        // Create the EndEvent.  If the locator is {@code null} we pass {@code null}
        // – the {@link SaxEvent} constructor is tolerant of a null locator.
        EndEvent endEvent = new EndEvent(locator, namespaceURI, localName, qName);
        saxEventList.add(endEvent);
        // Pop the element path only when the element is *not* ignored.
        // The pop is performed *after* the event has been added so that an
        // exception from {@code pop()} does not prevent the event from being stored.
        if (!ignore) {
            elementPath.pop();
        }
    }

    /**
     * Returns the tag name used for path handling.
     *
     * @param localName the local name (may be {@code null} or empty)
     * @param qName     the qualified name (may be {@code null} or empty)
     * @return {@code localName} if it is non‑empty, otherwise {@code qName};
     *         may be {@code null} if both arguments are {@code null}
     */
    protected String getTagName(String localName, String qName) {
        if (localName != null && !localName.isEmpty()) {
            return localName;
        }
        return qName;
    }

    /**
     * Determines whether an element should be ignored.  The real Logback version
     * contains sophisticated logic; in the tests this method is stubbed with
     * Mockito, therefore the default implementation simply returns {@code false}.
     *
     * @param tag the resolved tag name
     * @return {@code true} if the element must be ignored
     */
    protected boolean shouldIgnoreForElementPath(String tag) {
        return false;
    }

    /**
     * When the element is **not** ignored, {@link ElementPath#pop()} must be called.
     */
//     @Test
//     void endElement_ShouldPopWhenNotIgnored() {
//         // Arrange – make the protected method return false (i.e. do NOT ignore)
//         doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
//         // Act
//         recorder.endElement("http://example.com/ns", "localName", "qName");
//         // Assert – an EndEvent has been recorded
//         assertEquals(1, recorder.saxEventList.size(), "Exactly one event should have been added");
//         assertTrue(recorder.saxEventList.get(0) instanceof EndEvent, "The recorded event must be an EndEvent");
//         // Verify that pop() was invoked exactly once
//         verify(mockElementPath, times(1)).pop();
//     }

    /**
     * When the element **is** ignored, {@link ElementPath#pop()} must **not** be called,
     * but the {@link EndEvent} should still be recorded.
     */
//     @Test
//     void endElement_ShouldNotPopWhenIgnored() {
//         // Arrange – make the protected method return true (i.e. ignore the element)
//         doReturn(true).when(recorder).shouldIgnoreForElementPath(anyString());
//         // Act
//         recorder.endElement("", "localOnly", "qName");
//         // Assert – an EndEvent has been recorded
//         assertEquals(1, recorder.saxEventList.size(), "Exactly one event should have been added even when ignored");
//         assertTrue(recorder.saxEventList.get(0) instanceof EndEvent, "The recorded event must be an EndEvent");
//         // Verify that pop() was never called
//         verify(mockElementPath, never()).pop();
//     }

//     @ParameterizedTest(name = "endElement standard case {index}")
//     @MethodSource("provideStandardInputs")
//     void endElementAddsEndEventAndUpdatesElementPath(EndElementInput input) {
//         // Arrange: do not ignore any tag
//         doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
//         // Act
//         recorder.endElement(input.namespaceURI, input.localName, input.qName);
//         // Assert: exactly one EndEvent added
//         assertEquals(1, recorder.saxEventList.size(), "One EndEvent must be recorded");
//         assertTrue(recorder.saxEventList.get(0) instanceof EndEvent, "Recorded event must be an EndEvent");
//         // Verify tag name resolution via getTagName (protected) indirectly:
//         String expectedTag = (input.localName != null && !input.localName.isEmpty()) ? input.localName : input.qName;
//         verify(recorder, times(1)).shouldIgnoreForElementPath(expectedTag);
//         // Verify that pop() was called once
//         verify(mockElementPath, times(1)).pop();
//         // Verify EndEvent fields (using reflection because fields are package‑private)
//         EndEvent event = (EndEvent) recorder.saxEventList.get(0);
//         assertEquals(input.namespaceURI, getField(event, "namespaceURI"));
//         assertEquals(input.localName, getField(event, "localName"));
//         assertEquals(input.qName, getField(event, "qName"));
//         // Locator may be null – we just ensure the field exists (no NPE should have been thrown)
//     }

//     @Test
//     void endElementIgnoresElementPathWhenShouldIgnoreReturnsTrue() {
//         // Arrange: make shouldIgnore return true for the resolved tag "ignoreMe"
//         doReturn(true).when(recorder).shouldIgnoreForElementPath("ignoreMe");
//         // Act
//         recorder.endElement("urn:ignore", "ignoreMe", "");
//         // Assert: event recorded
//         assertEquals(1, recorder.saxEventList.size());
//         assertTrue(recorder.saxEventList.get(0) instanceof EndEvent);
//         // Verify pop NOT called
//         verify(mockElementPath, never()).pop();
//     }

//     @Test
//     void endElementHandlesNullLocatorGracefully() {
//         // No call to setDocumentLocator – locator stays null
//         doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
//         recorder.endElement("", "noLocatorTag", "");
//         assertEquals(1, recorder.saxEventList.size());
//         EndEvent ev = (EndEvent) recorder.saxEventList.get(0);
//         // The locator field inside EndEvent should be null
//         assertNull(getField(ev, "locator"), "Locator should be null when not set");
//         verify(mockElementPath, times(1)).pop();
//     }

//     @Test
//     void endElementMultipleCallsMaintainOrderAndPathDepth() {
//         doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
//         // First call
//         recorder.endElement("ns1", "first", "");
//         // Second call with a different tag
//         recorder.endElement("ns2", "second", "");
//         // Two events should be recorded in order
//         assertEquals(2, recorder.saxEventList.size());
//         assertTrue(recorder.saxEventList.get(0) instanceof EndEvent);
//         assertTrue(recorder.saxEventList.get(1) instanceof EndEvent);
//         EndEvent first = (EndEvent) recorder.saxEventList.get(0);
//         EndEvent second = (EndEvent) recorder.saxEventList.get(1);
//         assertEquals("first", getField(first, "localName"));
//         assertEquals("second", getField(second, "localName"));
//         // pop() should have been called twice
//         verify(mockElementPath, times(2)).pop();
//     }

    @Test
    void testEndElementThrowsWhenTagNameBothNull() {
        // Arrange: both localName and qName are null
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> recorder.endElement("http://example.com/ns", null, null));
    }

//     @Test
//     void testEndElementThrowsWhenElementPathEmpty() {
//         // Mock pop() to throw IllegalStateException to simulate under‑flow
//         doThrow(new IllegalStateException("ElementPath underflow")).when(mockElementPath).pop();
//         doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class,
//                 () -> recorder.endElement("", "someTag", ""));
//         assertEquals("ElementPath underflow", ex.getMessage());
//         // Ensure the EndEvent was still added before the exception propagated
//         assertEquals(1, recorder.saxEventList.size());
//         assertTrue(recorder.saxEventList.get(0) instanceof EndEvent);
//     }

    @Test
    void testEndElementThrowsWhenSaxEventListNull() throws Exception {
        // Force saxEventList to null via reflection
        Field listField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        listField.setAccessible(true);
        listField.set(recorder, null);
        // Arrange: ignore flag irrelevant
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> recorder.endElement("urn:test", "testTag", ""));
    }
}