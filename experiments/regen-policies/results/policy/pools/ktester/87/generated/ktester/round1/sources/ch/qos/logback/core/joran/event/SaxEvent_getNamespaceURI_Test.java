package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getNamespaceURI_Test {

    // -------------------------------------------------------------------------
    private static final String TEST_NAMESPACE = "http://example.com/ns";

    private static final String TEST_LOCAL_NAME = "localName";

    private static final String TEST_QNAME = "prefix:localName";

    @Mock
    Locator // injected by Mockito
    locatorMock;

    // object under test
    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is already initialised by MockitoExtension.
        // Create a fresh SaxEvent instance for each test.
        saxEvent = new SaxEvent(TEST_NAMESPACE, TEST_LOCAL_NAME, TEST_QNAME, locatorMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        saxEvent = null;
    }

    /**
     * Provides a stream of arguments for {@link #getNamespaceURI_parameterized(String, String, Locator)}.
     *
     * Each argument corresponds to a test case from the supplied JSON specification.
     */
    private static Stream<Arguments> namespaceUriProvider() {
        // 1. null namespace
        Arguments caseNull = Arguments.of(null, null, new LocatorImpl());
        // 2. regular non‑null namespace with a real LocatorImpl
        Arguments caseRegular = Arguments.of("http://example.com/ns", "http://example.com/ns", new LocatorImpl());
        // 3. empty string namespace
        Arguments caseEmpty = Arguments.of("", "", new LocatorImpl());
        // 4. whitespace‑only namespace
        Arguments caseWhitespace = Arguments.of("   ", "   ", new LocatorImpl());
        // 5. complex URI with special characters
        Arguments caseComplex = Arguments.of("urn:example:foo-bar_baz?query=1#fragment", "urn:example:foo-bar_baz?query=1#fragment", new LocatorImpl());
        // 6. localName and qName identical to namespace (should not affect result)
        Arguments caseIdenticalFields = Arguments.of("http://example.com/ns", "http://example.com/ns", new LocatorImpl());
        // 7. very long namespace (over 1000 characters)
        String veryLongNamespace = "http://example.com/veryLongNamespace" + "a".repeat(1000);
        Arguments caseVeryLong = Arguments.of(veryLongNamespace, veryLongNamespace, new LocatorImpl());
        return Stream.of(caseNull, caseRegular, caseEmpty, caseWhitespace, caseComplex, caseIdenticalFields, caseVeryLong);
    }

    @Test
    @DisplayName("getNamespaceURI() returns the namespace supplied to the constructor")
    void getNamespaceURI_returnsProvidedValue() {
        // When
        String result = saxEvent.getNamespaceURI();
        // Then
        assertEquals(TEST_NAMESPACE, result, "The namespace URI returned by getNamespaceURI() should match the value passed to the constructor");
    }

    @Test
    @DisplayName("getNamespaceURI() correctly handles a null namespace")
    void getNamespaceURI_handlesNullNamespace() {
        // Given
        SaxEvent eventWithNullNamespace = new SaxEvent(null, TEST_LOCAL_NAME, TEST_QNAME, locatorMock);
        // When
        String result = eventWithNullNamespace.getNamespaceURI();
        // Then
        assertNull(result, "When the namespace URI is null, getNamespaceURI() should return null");
    }

    @ParameterizedTest(name = "[{index}] namespaceURI=''{0}'' → expected=''{1}''")
    @MethodSource("namespaceUriProvider")
    @DisplayName("getNamespaceURI() returns the exact namespace supplied to the constructor (parameterized)")
    void getNamespaceURI_parameterized(String namespaceURI, String expected, Locator locator) {
        // Arrange: placeholder values for localName and qName – they are irrelevant for this method.
        String localName = "element";
        String qName = "ns:element";
        SaxEvent event = new SaxEvent(namespaceURI, localName, qName, locator);
        // Act
        String actual = event.getNamespaceURI();
        // Assert
        assertEquals(expected, actual, () -> String.format("Expected namespaceURI='%s' but got '%s'", expected, actual));
    }
}
