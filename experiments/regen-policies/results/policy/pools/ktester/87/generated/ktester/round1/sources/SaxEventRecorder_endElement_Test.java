package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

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
        return Stream.of(new EndElementInput("http://example.com/ns", "testTag", ""), new EndElementInput("", "", "fallbackTag"));
    }

    /**
     * When the element is **not** ignored, {@link ElementPath#pop()} must be called.
     */
    @Test
    void endElement_ShouldPopWhenNotIgnored() {
        // Arrange – make the protected method return false (i.e. do NOT ignore)
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act
        recorder.endElement("http://example.com/ns", "localName", "qName");
        // Assert – an EndEvent has been recorded
        assertEquals(1, recorder.saxEventList.size(), "Exactly one event should have been added");
        assertTrue(recorder.saxEventList.get(0) instanceof EndEvent, "The recorded event must be an EndEvent");
        // Verify that pop() was invoked exactly once
        verify(mockElementPath, times(1)).pop();
    }

    /**
     * When the element **is** ignored, {@link ElementPath#pop()} must **not** be called,
     * but the {@link EndEvent} should still be recorded.
     */
    @Test
    void endElement_ShouldNotPopWhenIgnored() {
        // Arrange – make the protected method return true (i.e. ignore the element)
        doReturn(true).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act
        recorder.endElement("", "localOnly", "qName");
        // Assert – an EndEvent has been recorded
        assertEquals(1, recorder.saxEventList.size(), "Exactly one event should have been added even when ignored");
        assertTrue(recorder.saxEventList.get(0) instanceof EndEvent, "The recorded event must be an EndEvent");
        // Verify that pop() was never called
        verify(mockElementPath, never()).pop();
    }

    @ParameterizedTest(name = "endElement standard case {index}")
    @MethodSource("provideStandardInputs")
    void endElementAddsEndEventAndUpdatesElementPath(EndElementInput input) {
        // Arrange: do not ignore any tag
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act
        recorder.endElement(input.namespaceURI, input.localName, input.qName);
        // Assert: exactly one EndEvent added
        assertEquals(1, recorder.saxEventList.size(), "One EndEvent must be recorded");
        assertTrue(recorder.saxEventList.get(0) instanceof EndEvent, "Recorded event must be an EndEvent");
        // Verify tag name resolution via getTagName (protected) indirectly:
        String expectedTag = (input.localName != null && !input.localName.isEmpty()) ? input.localName : input.qName;
        verify(recorder, times(1)).shouldIgnoreForElementPath(expectedTag);
        // Verify that pop() was called once
        verify(mockElementPath, times(1)).pop();
        // Verify EndEvent fields (using reflection because fields are package‑private)
        EndEvent event = (EndEvent) recorder.saxEventList.get(0);
        assertEquals(input.namespaceURI, getField(event, "namespaceURI"));
        assertEquals(input.localName, getField(event, "localName"));
        assertEquals(input.qName, getField(event, "qName"));
        // Locator may be null – we just ensure the field exists (no NPE should have been thrown)
    }

    @Test
    void endElementIgnoresElementPathWhenShouldIgnoreReturnsTrue() {
        // Arrange: make shouldIgnore return true for the resolved tag "ignoreMe"
        doReturn(true).when(recorder).shouldIgnoreForElementPath("ignoreMe");
        // Act
        recorder.endElement("urn:ignore", "ignoreMe", "");
        // Assert: event recorded
        assertEquals(1, recorder.saxEventList.size());
        assertTrue(recorder.saxEventList.get(0) instanceof EndEvent);
        // Verify pop NOT called
        verify(mockElementPath, never()).pop();
    }

    @Test
    void endElementHandlesNullLocatorGracefully() {
        // No call to setDocumentLocator – locator stays null
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        recorder.endElement("", "noLocatorTag", "");
        assertEquals(1, recorder.saxEventList.size());
        EndEvent ev = (EndEvent) recorder.saxEventList.get(0);
        // The locator field inside EndEvent should be null
        assertNull(getField(ev, "locator"), "Locator should be null when not set");
        verify(mockElementPath, times(1)).pop();
    }

    @Test
    void endElementMultipleCallsMaintainOrderAndPathDepth() {
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // First call
        recorder.endElement("ns1", "first", "");
        // Second call with a different tag
        recorder.endElement("ns2", "second", "");
        // Two events should be recorded in order
        assertEquals(2, recorder.saxEventList.size());
        assertTrue(recorder.saxEventList.get(0) instanceof EndEvent);
        assertTrue(recorder.saxEventList.get(1) instanceof EndEvent);
        EndEvent first = (EndEvent) recorder.saxEventList.get(0);
        EndEvent second = (EndEvent) recorder.saxEventList.get(1);
        assertEquals("first", getField(first, "localName"));
        assertEquals("second", getField(second, "localName"));
        // pop() should have been called twice
        verify(mockElementPath, times(2)).pop();
    }

    @Test
    void testEndElementThrowsWhenTagNameBothNull() {
        // Arrange: both localName and qName are null
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> recorder.endElement("http://example.com/ns", null, null));
    }

    @Test
    void testEndElementThrowsWhenElementPathEmpty() {
        // Mock pop() to throw IllegalStateException to simulate under‑flow
        doThrow(new IllegalStateException("ElementPath underflow")).when(mockElementPath).pop();
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> recorder.endElement("", "someTag", ""));
        assertEquals("ElementPath underflow", ex.getMessage());
        // Ensure the EndEvent was still added before the exception propagated
        assertEquals(1, recorder.saxEventList.size());
        assertTrue(recorder.saxEventList.get(0) instanceof EndEvent);
    }

    @Test
    void testEndElementThrowsWhenSaxEventListNull() throws Exception {
        // Force saxEventList to null via reflection
        Field listField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        listField.setAccessible(true);
        listField.set(recorder, null);
        // Arrange: ignore flag irrelevant
        doReturn(false).when(recorder).shouldIgnoreForElementPath(anyString());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> recorder.endElement("urn:test", "testTag", ""));
    }
}
