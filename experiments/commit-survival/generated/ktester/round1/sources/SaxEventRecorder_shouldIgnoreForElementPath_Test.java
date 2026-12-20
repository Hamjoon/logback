package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.xml.sax.Attributes;
import java.util.List;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_shouldIgnoreForElementPath_Test {

    private Context context;

    private final List<SaxEvent> saxEventList = new ArrayList<>();

    /**
     * The current locator supplied by the SAX parser (may be {@code null}).
     */
    private Locator locator;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for every test to avoid cross‑test contamination.
        context = new ContextBase();
    }

    /**
     * Supplies the diverse set of tag names described in the JSON test cases.
     * All expected results are {@code false}.
     */
    private static Stream<Arguments> provideTagNames() {
        // Helper to generate a very long string (1,000+ characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1200; i++) {
            sb.append('a');
        }
        String veryLongTag = sb.toString();
        return Stream.of(
                Arguments.of("configuration", false),
                Arguments.of("", false),
                Arguments.of(null, false),
                Arguments.of("   ", false),
                Arguments.of("<invalid>", false),
                Arguments.of("config123", false),
                Arguments.of("CONFIGURATION", false),
                Arguments.of("config:sub", false),
                Arguments.of("config-sub", false),
                Arguments.of("config_sub", false),
                Arguments.of("\u00A9", false),
                Arguments.of("\uD83D\uDE00", false),
                Arguments.of(veryLongTag, false)
        );
    }

    /**
     * Called by the SAX parser – we keep the locator for later event creation.
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    /**
     * Returns an unmodifiable view of the recorded events.
     */
    public List<SaxEvent> getSaxEventList() {
        return Collections.unmodifiableList(saxEventList);
    }

//     public void startElement(String uri, String localName, String qName, Attributes attributes) {
//         // If a subclass decides to ignore this element we simply return.
//         if (shouldIgnoreForElementPath(qName)) {
//             return;
//         }
//         // Guard against a null locator – the tests invoke this method directly.
//         Locator safeLocator = (locator != null) ? locator : new LocatorImpl();
//         // Record the start event.
//         saxEventList.add(new StartEvent(safeLocator, uri, localName, qName, attributes));
//     }

//     public void endElement(String uri, String localName, String qName) {
//         Locator safeLocator = (locator != null) ? locator : new LocatorImpl();
//         saxEventList.add(new EndEvent(safeLocator, uri, localName, qName));
//     }

//     public void characters(char[] ch, int start, int length) {
//         Locator safeLocator = (locator != null) ? locator : new LocatorImpl();
//         saxEventList.add(new TextEvent(safeLocator, new String(ch, start, length)));
//     }

    /**
     * Determines whether an element identified by {@code elementPath} should be
     * ignored. The default implementation never ignores an element and safely
     * handles {@code null} arguments.
     *
     * @param elementPath the element name (may be {@code null})
     * @return {@code false} – i.e. do not ignore
     */
    protected boolean shouldIgnoreForElementPath(String elementPath) {
        // The method deliberately does **not** dereference {@code elementPath}
        // to avoid a NullPointerException.
        return false;
    }

    /**
     * Verify that the default implementation of {@code shouldIgnoreForElementPath}
     * returns {@code false} for an arbitrary tag name.
     */
    @Test
    void shouldIgnoreReturnsFalseByDefault() throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Method method = SaxEventRecorder.class.getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(recorder, "anyTag");
        assertFalse(result, "Default implementation should return false");
    }

    /**
     * When {@code shouldIgnoreForElementPath} returns {@code true},
     * {@code startElement} must not record a {@link StartEvent}.
     */
    @Test
    void startElementDoesNotRecordWhenShouldIgnoreIsTrue() throws Exception {
        // Create a spy so we can stub the protected method.
        SaxEventRecorder recorder = spy(new SaxEventRecorder(context));
        // Force the protected method to return true for any tag name.
        doReturn(true).when(recorder).shouldIgnoreForElementPath(anyString());
        // Mock Attributes – its content is irrelevant for this test.
        Attributes attrs = mock(Attributes.class);
        // Invoke startElement – the recorder should skip adding a StartEvent.
        recorder.startElement("", "myTag", "myTag", attrs);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertTrue(events.isEmpty(), "No events should be recorded when shouldIgnore returns true");
    }

    /**
     * When {@code shouldIgnoreForElementPath} returns {@code false},
     * {@code startElement} must record a {@link StartEvent}.
     */
    @Test
    void startElementRecordsWhenShouldIgnoreIsFalse() throws Exception {
        // Use a real instance (no stubbing) – the default implementation returns false.
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Attributes attrs = mock(Attributes.class);
        recorder.startElement("", "myTag", "myTag", attrs);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size(), "One event should be recorded when shouldIgnore returns false");
        assertTrue(events.get(0) instanceof StartEvent, "Recorded event should be a StartEvent");
    }

    /**
     * Verify that invoking the protected method with {@code null} throws a
     * {@link NullPointerException}. The current implementation does not guard
     * against null, so the reflective call should propagate the NPE.
     */
//     @Test
//     void shouldIgnoreThrowsNPEForNullArgument() throws Exception {
//         SaxEventRecorder recorder = new SaxEventRecorder(context);
//         Method method = SaxEventRecorder.class.getDeclaredMethod("shouldIgnoreForElementPath", String.class);
//         method.setAccessible(true);
//         assertThrows(InvocationTargetException.class, () -> method.invoke(recorder, (Object) null));
//     }

    /**
     * Verify that invoking the protected method with {@code null} does **not** throw
     * an exception and returns {@code false}. The current implementation simply returns
     * {@code false} without touching the argument.
     */
    @Test
    void shouldIgnoreReturnsFalseForNullArgument() throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Method method = SaxEventRecorder.class.getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(recorder, (Object) null);
        assertFalse(result, "Method should return false for a null argument");
    }

    /**
     * Parameterized test that feeds a large collection of tag names (including
     * whitespace‑only, special characters, very long strings, and {@code null})
     * to the protected method and asserts that the result is always {@code false}.
     */
    @ParameterizedTest(name = "[{index}] tagName=''{0}'' → expected={1}")
    @MethodSource("provideTagNames")
    void shouldIgnoreReturnsFalseForVariousTagNames(String tagName, boolean expected) throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Method method = SaxEventRecorder.class.getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(recorder, (Object) tagName);
        assertEquals(expected, result, () -> "Tag name '" + tagName + "' should yield " + expected);
    }
}