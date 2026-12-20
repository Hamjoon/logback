package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getNamespaceURI_Test {

    private static final String NS_URI = "http://example.com/ns";

    private static final String LOCAL_NAME = "local";

    private static final String Q_NAME = "prefix:local";

    @Mock
    Locator // Mockito will provide a mock implementation
    mockLocator;

    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a SaxEvent instance with a non‑null namespace URI
        saxEvent = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required
        saxEvent = null;
    }

    /**
     * Supplies test arguments for {@link #getNamespaceURI_variousEdgeCases(String, String)}.
     */
    private static Stream<Arguments> namespaceProvider() {
        String empty = "";
        String whitespace = "   \t\n  ";
        String special = "urn:example:!@#$%^&*()_+-=[]{}|;:',.<>/?`~";
        String unicode = "http://例子.测试/命名空间";
        // Build a very long string (10,000 'a' characters)
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String veryLong = sb.toString();
        return Stream.of(Arguments.of(empty, empty), Arguments.of(whitespace, whitespace), Arguments.of(special, special), Arguments.of(unicode, unicode), Arguments.of(veryLong, veryLong));
    }

    @Test
    @DisplayName("getNamespaceURI() returns the namespace URI supplied to the constructor")
    void getNamespaceURI_returnsProvidedValue() {
        // When
        String result = saxEvent.getNamespaceURI();
        // Then
        assertEquals(NS_URI, result, "The namespace URI should be the one passed to the constructor");
    }

    @Test
    @DisplayName("getNamespaceURI() returns null when the constructor receives a null namespace URI")
    void getNamespaceURI_returnsNullWhenNamespaceIsNull() {
        // Given a SaxEvent created with a null namespace URI
        SaxEvent eventWithNullNs = new SaxEvent(null, LOCAL_NAME, Q_NAME, mockLocator);
        // When
        String result = eventWithNullNs.getNamespaceURI();
        // Then
        assertNull(result, "The namespace URI should be null when constructed with a null value");
    }

    /**
     * Parameterized test covering a variety of edge‑case namespace URI values:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace only</li>
     *   <li>string with special characters</li>
     *   <li>Unicode characters</li>
     *   <li>very long string (several kilobytes)</li>
     * </ul>
     * The expected result is always the exact string that was supplied to the constructor.
     */
    @ParameterizedTest(name = "{index} => namespace=''{0}''")
    @MethodSource("namespaceProvider")
    @DisplayName("getNamespaceURI() returns the exact namespace string for various edge cases")
    void getNamespaceURI_variousEdgeCases(String namespace, String expected) {
        // Arrange: create a SaxEvent with the supplied namespace value
        SaxEvent event = new SaxEvent(namespace, LOCAL_NAME, Q_NAME, mockLocator);
        // Act
        String result = event.getNamespaceURI();
        // Assert
        assertEquals(expected, result, () -> "Expected namespace URI to be exactly the supplied value");
    }
}
