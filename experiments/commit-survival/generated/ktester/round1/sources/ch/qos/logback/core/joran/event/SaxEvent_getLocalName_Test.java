package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getLocalName_Test {

    // ---- Test fixtures ----------------------------------------------------
    private static final String NS_URI = "http://example.com/ns";
    private static final String LOCAL_NAME = "testElement";
    private static final String Q_NAME = "ns:testElement";

    @Mock
    Locator mockLocator; // supplied by MockitoExtension

    // instance under test
    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of SaxEvent makes a defensive copy of the supplied
        // Locator via new LocatorImpl(locator). Therefore we can safely pass a
        // mock (or a real) Locator – the copy will contain the same state at the
        // moment of construction. No further stubbing is needed for the
        // getLocalName() test.
        saxEvent = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        saxEvent = null;
    }

    private static Stream<Arguments> standardLocalNameProvider() {
        return Stream.of(
                Arguments.of("http://example.com/ns", "element", "ns:element", null, "element"),
                Arguments.of("", "rootNode", "rootNode", null, "rootNode"),
                Arguments.of(null, "config", "config", null, "config"),
                Arguments.of("http://example.org", "item123", "ex:item123", null, "item123")
        );
    }

    private static Stream<Arguments> edgeCaseLocalNameProvider() {
        return Stream.of(
                Arguments.of("http://example.com", "", "ex:", null, ""),
                Arguments.of("http://example.com", null, "ex:nullName", null, null),
                Arguments.of("http://example.com", "   ", "ex:   ", null, "   "),
                Arguments.of("http://example.com", "特殊字符", "ex:特殊字符", null, "特殊字符")
        );
    }

    private static Stream<Arguments> controlCharacterProvider() {
        return Stream.of(
                Arguments.of("http://example.com", "\n\t\r", "ex:ctrl", null, "\n\t\r"),
                Arguments.of("http://example.com", "\0\1\2", "ex:nullChars", null, "\0\1\2")
        );
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getLocalName() should return the local name supplied to the constructor")
    void getLocalName_returnsConstructorValue() {
        // when
        String result = saxEvent.getLocalName();
        // then
        assertEquals(LOCAL_NAME, result,
                "The local name returned by getLocalName() must match the value passed to the constructor");
    }

    @Test
    @DisplayName("getLocalName() should return null when the local name is null")
    void getLocalName_returnsNullWhenConstructorArgIsNull() {
        // given
        SaxEvent eventWithNullLocalName = new SaxEvent(NS_URI, null, Q_NAME, mockLocator);
        // when
        String result = eventWithNullLocalName.getLocalName();
        // then
        assertNull(result,
                "When the constructor receives a null localName, getLocalName() should return null");
    }

    // Parameterized tests for the "Standard local name values" group
    @ParameterizedTest(name = "{index} => ns={0}, local={1}, qName={2}")
    @MethodSource("standardLocalNameProvider")
    @DisplayName("Standard local name values")
    void standardLocalNameValues(String ns, String local, String qName, Locator locator, String expected) {
        SaxEvent ev = new SaxEvent(ns, local, qName, locator);
        assertEquals(expected, ev.getLocalName(),
                "Expected local name to be returned unchanged for standard inputs");
    }

    // Parameterized tests for the "Edge cases for local name" group
    @ParameterizedTest(name = "{index} => local=\"{1}\"")
    @MethodSource("edgeCaseLocalNameProvider")
    @DisplayName("Edge cases for local name")
    void edgeCaseLocalName(String ns, String local, String qName, Locator locator, String expected) {
        SaxEvent ev = new SaxEvent(ns, local, qName, locator);
        assertEquals(expected, ev.getLocalName(),
                "Edge case handling of local name failed");
    }

    // Test that Locator does not influence getLocalName()
    @Test
    @DisplayName("Locator does not influence getLocalName()")
    void locatorDoesNotInfluenceLocalName() {
        // non‑null locator
        Locator realLocator = new LocatorImpl();
        SaxEvent ev = new SaxEvent("http://example.com", "node", "ex:node", realLocator);
        assertEquals("node", ev.getLocalName(),
                "Locator should have no effect on the value returned by getLocalName()");
    }

    // Very long local name (10,000 characters)
    @Test
    @DisplayName("Very long local name is returned unchanged")
    void veryLongLocalName() {
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longName = sb.toString();
        SaxEvent ev = new SaxEvent("http://example.com/long", longName, "ex:long", null);
        assertEquals(longName, ev.getLocalName(),
                "The very long local name should be returned without truncation");
    }

    // Control characters tests
    @ParameterizedTest(name = "{index} => local=\"{1}\"")
    @MethodSource("controlCharacterProvider")
    @DisplayName("Local name with control characters")
    void controlCharacters(String ns, String local, String qName, Locator locator, String expected) {
        SaxEvent ev = new SaxEvent(ns, local, qName, locator);
        assertEquals(expected, ev.getLocalName(),
                "Control characters must be preserved exactly");
    }

    // Local name containing colon characters
    @Test
    @DisplayName("Local name containing colon characters is returned unchanged")
    void localNameWithColons() {
        SaxEvent ev = new SaxEvent("http://example.com", "name:with:colon", "ex:name:with:colon", null);
        assertEquals("name:with:colon", ev.getLocalName(),
                "Colon characters inside the local name must be preserved");
    }

    // Reference identity check
    @Test
    @DisplayName("getLocalName() returns the same String instance supplied to the constructor")
    void referenceIdentityCheck() {
        // ensure a distinct object
        String sameString = new String("identicalString");
        SaxEvent ev = new SaxEvent("http://example.com", sameString, "ex:identicalString", null);
        assertSame(sameString, ev.getLocalName(),
                "The returned string should be the exact same instance that was passed in");
    }

    // All fields null (including localName)
    @Test
    @DisplayName("All fields null (including localName) results in getLocalName() returning null")
    void allFieldsNull() {
        SaxEvent ev = new SaxEvent(null, null, null, null);
        assertNull(ev.getLocalName(),
                "When all constructor arguments are null, getLocalName() must return null");
    }
}