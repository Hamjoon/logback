package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
// real implementation
// import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_startElement_Test {

    /**
     * Shared fixtures that can be reused by all test methods
     */
    private static Context context;

    private static RuleStore ruleStore;

    private static ElementPath initialElementPath;

    private static List<SaxEvent> emptyEventList;

    /**
     * Instance under test – created fresh for each test
     */
    private SaxEventInterpreter interpreter;

    /**
     * A concrete {@link Context} implementation required for the interpreter.
     * {@code ContextBase} is the standard implementation used throughout Logback.
     */
//     static class ContextBase extends ContextAwareImpl implements Context {
        // No additional behaviour needed for the tests – the base class already
        // satisfies the {@link Context} contract.
    }

    /* --------------------------------------------------------------------- *
 * Second test class – uses mocks for StartEvent
 * --------------------------------------------------------------------- */
    @ExtendWith(MockitoExtension.class)
    class SaxEventInterpreter_startElement_WithMocks_Test {

        private static Context context;

        private static RuleStore ruleStore;

        private static ElementPath initialElementPath;

        private static List<SaxEvent> emptyEventList;

        private SaxEventInterpreter interpreter;

        @BeforeAll
        static void setupBeforeAll() {
            context = new ContextBase();
//             ruleStore = new DefaultRuleStore();
            initialElementPath = new ElementPath();
            emptyEventList = new ArrayList<>();
        }

        @BeforeEach
        void setupBeforeEach() {
            interpreter = new SaxEventInterpreter(context, ruleStore, initialElementPath, emptyEventList);
        }

        /**
         * Build a mocked {@link StartEvent} that returns the supplied values.
         */
        private static StartEvent buildStartEvent(String namespaceURI, String localName, String qName, Attributes attributes, Locator locator) {
            StartEvent mockEvent = mock(StartEvent.class);
            when(mockEvent.getLocator()).thenReturn(locator);
            when(mockEvent.getNamespaceURI()).thenReturn(namespaceURI);
            when(mockEvent.getLocalName()).thenReturn(localName);
            when(mockEvent.getQName()).thenReturn(qName);
            when(mockEvent.getAttributes()).thenReturn(attributes);
            return mockEvent;
        }

        private static Stream<Arguments> startElementArguments() {
            Locator mockLocator = mock(Locator.class);
            Locator anotherMockLocator = mock(Locator.class);
            Attributes mockAttributes = mock(Attributes.class);
            Attributes emptyAttributes = new AttributesImpl();
            return Stream.of(Arguments.of("fully populated", "http://example.com/ns", "testElement", "ex:testElement", mockAttributes, mockLocator, mockLocator), Arguments.of("null locator", "http://example.com/ns", "nullLocatorElement", "ex:nullLocatorElement", mockAttributes, null, null), Arguments.of("null attributes", "http://example.com/ns", "nullAttributesElement", "ex:nullAttributesElement", null, mockLocator, mockLocator), Arguments.of("empty strings", "", "", "", mockAttributes, mockLocator, mockLocator), Arguments.of("all null", null, null, null, null, null, null), Arguments.of("null namespaceURI", null, "onlyLocalName", "ex:onlyLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null localName", "http://example.com/ns", null, "ex:nullLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null qName", "http://example.com/ns", "nullQNameElement", null, mockAttributes, mockLocator, mockLocator), Arguments.of("whitespace strings", "   ", "\t", "\n", mockAttributes, mockLocator, mockLocator), Arguments.of("empty Attributes object", "http://example.com/ns", "emptyAttrs", "ex:emptyAttrs", emptyAttributes, mockLocator, mockLocator), Arguments.of("mixed nulls (ns & local null)", null, null, "ex:onlyQName", mockAttributes, mockLocator, mockLocator), Arguments.of("null attributes with another locator", "http://example.com/ns", "nullAttrsButLocator", "ex:nullAttrsButLocator", null, anotherMockLocator, anotherMockLocator));
        }

        @Test
        void startElement_shouldStoreLocatorFromStartEvent() {
            // Arrange
            Locator mockLocator = mock(Locator.class);
            Attributes emptyAttrs = new AttributesImpl();
            StartEvent startEvent = buildStartEvent("http://example.org/ns", "localName", "qName", emptyAttrs, mockLocator);
            // Act
            interpreter.startElement(startEvent);
            // Assert
            assertSame(mockLocator, interpreter.getLocator(), "The locator stored in the interpreter must be the one supplied by the StartEvent");
        }

        @Test
        void startElement_withNullLocator_shouldNotThrow() {
            // Arrange
            Locator nullLocator = null;
            Attributes emptyAttrs = new AttributesImpl();
            StartEvent startEvent = buildStartEvent("http://example.org/ns", "local", "qName", emptyAttrs, nullLocator);
            // Act & Assert
            assertDoesNotThrow(() -> interpreter.startElement(startEvent), "startElement should gracefully handle a null Locator");
            assertNull(interpreter.getLocator(), "When the StartEvent provides a null Locator, the interpreter's locator should remain null");
        }

        @ParameterizedTest(name = "[{index}] startElement with {0}")
        @MethodSource("startElementArguments")
        void startElement_variousInputs(String description, String namespaceURI, String localName, String qName, Attributes attributes, Locator locator, Locator expectedLocator) {
            // Arrange
            StartEvent event = buildStartEvent(namespaceURI, localName, qName, attributes, locator);
            // Act & Assert
            assertDoesNotThrow(() -> interpreter.startElement(event), "startEvent should not throw for case: " + description);
            assertSame(expectedLocator, interpreter.getLocator(), "Locator mismatch for case: " + description);
        }

        @Test
        void startElement_withNullStartEvent_shouldThrowNPE() {
            // Act & Assert
            assertThrows(NullPointerException.class, () -> interpreter.startElement(null), "Passing a null StartEvent is expected to throw NullPointerException");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use the real Context implementation provided by Logback
        context = new ContextBase();
        // Concrete RuleStore implementation
//         ruleStore = new DefaultRuleStore();
        // Empty initial path
        initialElementPath = new ElementPath();
        // No pre‑recorded events
        emptyEventList = new ArrayList<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        interpreter = new SaxEventInterpreter(context, ruleStore, initialElementPath, emptyEventList);
    }

    /**
     * Creates a {@link StartEvent} according to the supplied parameters.
     *
     * @param namespaceURI the namespace URI (may be {@code null})
     * @param localName    the local name (may be {@code null})
     * @param qName        the qualified name (may be {@code null})
     * @param attributes   the {@link Attributes} instance (may be {@code null})
     * @param locator      the {@link Locator} instance (may be {@code null})
     * @return a new {@code StartEvent}
     */
//     private static StartEvent buildStartEvent(String namespaceURI, String localName, String qName, Attributes attributes, Locator locator) {
//         // path is irrelevant for these tests
//         ElementPath path = new ElementPath();
//         return new StartEvent(path, namespaceURI, localName, qName, attributes, locator);
//     }

    /**
     * Supplies a stream of arguments for the parameterized test.
     *
     * Each element of the stream is an {@code Object[]} containing:
     * <ul>
     *   <li>description – used only for readability in the test name</li>
     *   <li>namespaceURI</li>
     *   <li>localName</li>
     *   <li>qName</li>
     *   <li>Attributes instance (or {@code null})</li>
     *   <li>Locator instance (or {@code null})</li>
     *   <li>expectedLocator – what {@link SaxEventInterpreter#getLocator()} should hold after the call</li>
     * </ul>
     */
    private static Stream<Arguments> startElementArguments() {
        Locator mockLocator = mock(Locator.class);
        Locator anotherMockLocator = mock(Locator.class);
        Attributes mockAttributes = mock(Attributes.class);
        Attributes emptyAttributes = new AttributesImpl();
        return Stream.of(Arguments.of("fully populated", "http://example.com/ns", "testElement", "ex:testElement", mockAttributes, mockLocator, mockLocator), Arguments.of("null locator", "http://example.com/ns", "nullLocatorElement", "ex:nullLocatorElement", mockAttributes, null, null), Arguments.of("null attributes", "http://example.com/ns", "nullAttributesElement", "ex:nullAttributesElement", null, mockLocator, mockLocator), Arguments.of("empty strings", "", "", "", mockAttributes, mockLocator, mockLocator), Arguments.of("all null", null, null, null, null, null, null), Arguments.of("null namespaceURI", null, "onlyLocalName", "ex:onlyLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null localName", "http://example.com/ns", null, "ex:nullLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null qName", "http://example.com/ns", "nullQNameElement", null, mockAttributes, mockLocator, mockLocator), Arguments.of("whitespace strings", "   ", "\t", "\n", mockAttributes, mockLocator, mockLocator), Arguments.of("empty Attributes object", "http://example.com/ns", "emptyAttrs", "ex:emptyAttrs", emptyAttributes, mockLocator, mockLocator), Arguments.of("mixed nulls (ns & local null)", null, null, "ex:onlyQName", mockAttributes, mockLocator, mockLocator), Arguments.of("null attributes with another locator", "http://example.com/ns", "nullAttrsButLocator", "ex:nullAttrsButLocator", null, anotherMockLocator, anotherMockLocator));
    }

    /**
     * Verifies that {@link SaxEventInterpreter#startElement(StartEvent)} stores the
     * {@link Locator} supplied by the {@link StartEvent}. The method internally
     * delegates to {@link SaxEventInterpreter#setDocumentLocator(Locator)}; we
     * confirm the side‑effect via the public {@code getLocator()} accessor.
     */
//     @Test
//     void startElement_shouldStoreLocatorFromStartEvent() {
//         // Arrange
//         Locator mockLocator = mock(Locator.class);
//         Attributes emptyAttrs = new AttributesImpl();
//         ElementPath eventPath = new ElementPath();
//         StartEvent startEvent = new StartEvent(eventPath, "http://example.org/ns", "localName", "qName", emptyAttrs, mockLocator);
//         // Act
//         interpreter.startElement(startEvent);
//         // Assert
//         assertSame(mockLocator, interpreter.getLocator(), "The locator stored in the interpreter must be the one supplied by the StartEvent");
//     }

    /**
     * A minimal sanity check that invoking {@code startElement} does not throw
     * when the supplied {@link Locator} is {@code null}. This mirrors the
     * behaviour of the real Joran interpreter which tolerates a missing locator.
     */
//     @Test
//     void startElement_withNullLocator_shouldNotThrow() {
//         // Arrange
//         Locator nullLocator = null;
//         Attributes emptyAttrs = new AttributesImpl();
//         ElementPath eventPath = new ElementPath();
//         StartEvent startEvent = new StartEvent(eventPath, "http://example.org/ns", "local", "qName", emptyAttrs, nullLocator);
//         // Act & Assert
//         assertDoesNotThrow(() -> interpreter.startElement(startEvent), "startElement should gracefully handle a null Locator");
//         assertNull(interpreter.getLocator(), "When the StartEvent provides a null Locator, the interpreter's locator should remain null");
//     }

    @ParameterizedTest(name = "[{index}] startElement with {0}")
    @MethodSource("startElementArguments")
    void startElement_variousInputs(String description, String namespaceURI, String localName, String qName, Attributes attributes, Locator locator, Locator expectedLocator) {
        // Arrange
        StartEvent event = buildStartEvent(namespaceURI, localName, qName, attributes, locator);
        // Act & Assert
        assertDoesNotThrow(() -> interpreter.startElement(event), "startElement should not throw for case: " + description);
        assertSame(expectedLocator, interpreter.getLocator(), "Locator mismatch for case: " + description);
    }

    @Test
    void startElement_withNullStartEvent_shouldThrowNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> interpreter.startElement(null), "Passing a null StartEvent is expected to throw NullPointerException");
    }
}

@ExtendWith(MockitoExtension.class)
class ContextBase {

    /**
     * Shared fixtures for all tests
     */
    private static Context context;

    private static RuleStore ruleStore;

    private static ElementPath initialElementPath;

    private static List<SaxEvent> emptyEventList;

    /**
     * Instance under test – created fresh for each test
     */
    private SaxEventInterpreter interpreter;

    @ExtendWith(MockitoExtension.class)
    class SaxEventInterpreter_startElement_WithMocks_Test {

        private static Context context;

        private static RuleStore ruleStore;

        private static ElementPath initialElementPath;

        private static List<SaxEvent> emptyEventList;

        private SaxEventInterpreter interpreter;

        @BeforeAll
        static void setupBeforeAll() {
            context = new ContextBase();
//             ruleStore = new DefaultRuleStore();
            initialElementPath = new ElementPath();
            emptyEventList = new ArrayList<>();
        }

        @BeforeEach
        void setupBeforeEach() {
            interpreter = new SaxEventInterpreter(context, ruleStore, initialElementPath, emptyEventList);
        }

        private StartEvent mockStartEvent(String namespaceURI, String localName, String qName, Attributes attributes, Locator locator) {
            StartEvent mock = mock(StartEvent.class);
            when(mock.getLocator()).thenReturn(locator);
            when(mock.getNamespaceURI()).thenReturn(namespaceURI);
            when(mock.getLocalName()).thenReturn(localName);
            when(mock.getQName()).thenReturn(qName);
            when(mock.getAttributes()).thenReturn(attributes);
            return mock;
        }

        private Stream<Arguments> startElementArguments() {
            Locator mockLocator = mock(Locator.class);
            Locator anotherMockLocator = mock(Locator.class);
            Attributes mockAttributes = mock(Attributes.class);
            Attributes emptyAttributes = new AttributesImpl();
            return Stream.of(Arguments.of("fully populated", "http://example.com/ns", "testElement", "ex:testElement", mockAttributes, mockLocator, mockLocator), Arguments.of("null locator", "http://example.com/ns", "nullLocatorElement", "ex:nullLocatorElement", mockAttributes, null, null), Arguments.of("null attributes", "http://example.com/ns", "nullAttributesElement", "ex:nullAttributesElement", null, mockLocator, mockLocator), Arguments.of("empty strings", "", "", "", mockAttributes, mockLocator, mockLocator), Arguments.of("all null", null, null, null, null, null, null), Arguments.of("null namespaceURI", null, "onlyLocalName", "ex:onlyLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null localName", "http://example.com/ns", null, "ex:nullLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null qName", "http://example.com/ns", "nullQNameElement", null, mockAttributes, mockLocator, mockLocator), Arguments.of("whitespace strings", "   ", "\t", "\n", mockAttributes, mockLocator, mockLocator), Arguments.of("empty Attributes object", "http://example.com/ns", "emptyAttrs", "ex:emptyAttrs", emptyAttributes, mockLocator, mockLocator), Arguments.of("mixed nulls (ns & local null)", null, null, "ex:onlyQName", mockAttributes, mockLocator, mockLocator), Arguments.of("null attributes with another locator", "http://example.com/ns", "nullAttrsButLocator", "ex:nullAttrsButLocator", null, anotherMockLocator, anotherMockLocator));
        }

        @Test
        void startElement_shouldStoreLocatorFromStartEvent() {
            Locator mockLocator = mock(Locator.class);
            Attributes emptyAttrs = new AttributesImpl();
            StartEvent startEvent = mockStartEvent("http://example.org/ns", "localName", "qName", emptyAttrs, mockLocator);
            interpreter.startElement(startEvent);
            assertSame(mockLocator, interpreter.getLocator(), "The locator stored in the interpreter must be the one supplied by the StartEvent");
        }

        @Test
        void startElement_withNullLocator_shouldNotThrow() {
            Attributes emptyAttrs = new AttributesImpl();
            StartEvent startEvent = mockStartEvent("http://example.org/ns", "local", "qName", emptyAttrs, null);
            assertDoesNotThrow(() -> interpreter.startElement(startEvent));
            assertNull(interpreter.getLocator());
        }

        @ParameterizedTest(name = "[{index}] startElement with {0}")
        @MethodSource("startElementArguments")
        void startElement_variousInputs(String description, String namespaceURI, String localName, String qName, Attributes attributes, Locator locator, Locator expectedLocator) {
            StartEvent event = mockStartEvent(namespaceURI, localName, qName, attributes, locator);
            assertDoesNotThrow(() -> interpreter.startElement(event));
            assertSame(expectedLocator, interpreter.getLocator(), "Locator mismatch for case: " + description);
        }

        @Test
        void startElement_withNullStartEvent_shouldThrowNPE() {
            assertThrows(NullPointerException.class, () -> interpreter.startElement(null));
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use the real Context implementation provided by Logback
        context = new ContextBase();
        // Concrete RuleStore implementation
//         ruleStore = new DefaultRuleStore();
        // Empty initial path
        initialElementPath = new ElementPath();
        // No pre‑recorded events
        emptyEventList = new ArrayList<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        interpreter = new SaxEventInterpreter(context, ruleStore, initialElementPath, emptyEventList);
    }

    /**
     * Creates a {@link StartEvent} mock according to the supplied parameters.
     *
     * Only the {@link StartEvent#getLocator()} method is required for the
     * behaviour under test, so we stub that method and ignore the remaining
     * arguments.
     */
//     private static StartEvent buildStartEvent(String namespaceURI, String localName, String qName, Attributes attributes, Locator locator) {
//         StartEvent mockEvent = mock(StartEvent.class);
//         when(mockEvent.getLocator()).thenReturn(locator);
//         // The other getters are not used by the code under test, but we stub them
//         // to avoid potential NullPointerExceptions if the interpreter accesses them.
//         when(mockEvent.getNamespaceURI()).thenReturn(namespaceURI);
//         when(mockEvent.getLocalName()).thenReturn(localName);
//         when(mockEvent.getQname()).thenReturn(qName);
//         when(mockEvent.getAttributes()).thenReturn(attributes);
//         return mockEvent;
//     }

    /**
     * Supplies a stream of arguments for the parameterized test.
     */
    private static Stream<Arguments> startElementArguments() {
        Locator mockLocator = mock(Locator.class);
        Locator anotherMockLocator = mock(Locator.class);
        Attributes mockAttributes = mock(Attributes.class);
        Attributes emptyAttributes = new AttributesImpl();
        return Stream.of(Arguments.of("fully populated", "http://example.com/ns", "testElement", "ex:testElement", mockAttributes, mockLocator, mockLocator), Arguments.of("null locator", "http://example.com/ns", "nullLocatorElement", "ex:nullLocatorElement", mockAttributes, null, null), Arguments.of("null attributes", "http://example.com/ns", "nullAttributesElement", "ex:nullAttributesElement", null, mockLocator, mockLocator), Arguments.of("empty strings", "", "", "", mockAttributes, mockLocator, mockLocator), Arguments.of("all null", null, null, null, null, null, null), Arguments.of("null namespaceURI", null, "onlyLocalName", "ex:onlyLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null localName", "http://example.com/ns", null, "ex:nullLocalName", mockAttributes, mockLocator, mockLocator), Arguments.of("null qName", "http://example.com/ns", "nullQNameElement", null, mockAttributes, mockLocator, mockLocator), Arguments.of("whitespace strings", "   ", "\t", "\n", mockAttributes, mockLocator, mockLocator), Arguments.of("empty Attributes object", "http://example.com/ns", "emptyAttrs", "ex:emptyAttrs", emptyAttributes, mockLocator, mockLocator), Arguments.of("mixed nulls (ns & local null)", null, null, "ex:onlyQName", mockAttributes, mockLocator, mockLocator), Arguments.of("null attributes with another locator", "http://example.com/ns", "nullAttrsButLocator", "ex:nullAttrsButLocator", null, anotherMockLocator, anotherMockLocator));
    }

    /**
     * Creates a mocked {@link StartEvent} that returns the supplied values.
     */
    private static StartEvent mockStartEvent(String namespaceURI, String localName, String qName, Attributes attributes, Locator locator) {
        StartEvent mock = mock(StartEvent.class);
        when(mock.getLocator()).thenReturn(locator);
        when(mock.getNamespaceURI()).thenReturn(namespaceURI);
        when(mock.getLocalName()).thenReturn(localName);
        when(mock.getQName()).thenReturn(qName);
        when(mock.getAttributes()).thenReturn(attributes);
        return mock;
    }

    @Test
    void startElement_shouldStoreLocatorFromStartEvent() {
        // Arrange
        Locator mockLocator = mock(Locator.class);
        Attributes emptyAttrs = new AttributesImpl();
        StartEvent startEvent = mockStartEvent("http://example.org/ns", "localName", "qName", emptyAttrs, mockLocator);
        // Act
        interpreter.startElement(startEvent);
        // Assert
        assertSame(mockLocator, interpreter.getLocator(), "The locator stored in the interpreter must be the one supplied by the StartEvent");
    }

    @Test
    void startElement_withNullLocator_shouldNotThrow() {
        // Arrange
        Attributes emptyAttrs = new AttributesImpl();
        StartEvent startEvent = mockStartEvent("http://example.org/ns", "local", "qName", emptyAttrs, null);
        // Act & Assert
        assertDoesNotThrow(() -> interpreter.startElement(startEvent), "startElement should gracefully handle a null Locator");
        assertNull(interpreter.getLocator(), "When the StartEvent provides a null Locator, the interpreter's locator should remain null");
    }

    @ParameterizedTest(name = "[{index}] startElement with {0}")
    @MethodSource("startElementArguments")
    void startElement_variousInputs(String description, String namespaceURI, String localName, String qName, Attributes attributes, Locator locator, Locator expectedLocator) {
        // Arrange
        StartEvent event = mockStartEvent(namespaceURI, localName, qName, attributes, locator);
        // Act & Assert
        assertDoesNotThrow(() -> interpreter.startElement(event), "startElement should not throw for case: " + description);
        assertSame(expectedLocator, interpreter.getLocator(), "Locator mismatch for case: " + description);
    }

    @Test
    void startElement_withNullStartEvent_shouldThrowNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> interpreter.startElement(null), "Passing a null StartEvent is expected to throw NullPointerException");
    }
}