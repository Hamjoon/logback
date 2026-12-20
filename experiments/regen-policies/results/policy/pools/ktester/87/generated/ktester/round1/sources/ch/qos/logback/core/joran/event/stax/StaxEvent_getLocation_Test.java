package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added import
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class StaxEvent_getLocation_Test {

    // -----------------------------------------------------------------------
    private StaxEvent staxEvent;

    @Mock
    private Location // Mockito will initialise this mock
    mockLocation;

    /**
     * Minimal custom implementation of {@link Location} used for testing.
     */
    private static class CustomLocation implements Location {

        private final int lineNumber;

        private final int columnNumber;

        private final String systemId;

        CustomLocation(int lineNumber, int columnNumber, String systemId) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.systemId = systemId;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public int getColumnNumber() {
            return columnNumber;
        }

        @Override
        public int getCharacterOffset() {
            return -1;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return systemId;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mockLocation field is already initialised by MockitoExtension.
        // For the default test we create a StaxEvent with the mockLocation.
        staxEvent = new StaxEvent("sampleName", mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        staxEvent = null;
    }

    /**
     * Supplies a stream of arguments for the parameterized test above.
     */
    static Stream<Arguments> locationProvider() throws XMLStreamException {
        // 1. Real StAX Location from a simple XML document
        XMLInputFactory factory = XMLInputFactory.newInstance();
        XMLStreamReader reader = factory.createXMLStreamReader(new java.io.StringReader("<root attr='value'>text</root>"));
        // Move to the START_ELEMENT to obtain a meaningful location
        while (reader.hasNext()) {
            if (reader.next() == XMLStreamReader.START_ELEMENT) {
                break;
            }
        }
        Location realLocation = reader.getLocation();
        // 2. Custom stub implementation
        Location customLocation = new CustomLocation(10, 20, "customFile.xml");
        // 3. Mockito mock (re‑use the mock defined in the test class)
        // The mock will be injected by MockitoExtension at runtime, but we need a placeholder
        // for the method source; we will return a mock created here.
        Location mockLocation = mock(Location.class);
        return Stream.of(of("eventWithStandardLocation", realLocation, realLocation.getClass()), of("eventWithCustomLocation", customLocation, customLocation.getClass()), of("eventWithMockitoLocation", mockLocation, mockLocation.getClass()));
    }

    // -----------------------------------------------------------------------
    @Test
    void getLocation_ShouldReturnTheLocationProvidedInConstructor() {
        // Given – the fixture is prepared in @BeforeEach
        // When
        Location result = staxEvent.getLocation();
        // Then
        assertSame(mockLocation, result, "StaxEvent#getLocation() should return the exact Location instance supplied to the constructor");
    }

    /**
     * When a {@link StaxEvent} is created with a {@code null} {@link Location},
     * {@code getLocation()} must return {@code null} without throwing.
     */
    @Test
    void getLocation_WithNullLocation_ReturnsNull() {
        // Arrange: create a new instance with null location
        StaxEvent eventWithNull = new StaxEvent("eventWithNullLocation", null);
        // When
        Location result = eventWithNull.getLocation();
        // Then
        assertNull(result, "Expected getLocation() to return null when the constructor argument is null");
    }

    /**
     * Parameterized test that checks {@code getLocation()} works with various
     * {@link Location} implementations:
     * <ul>
     *   <li>A real StAX {@link Location} obtained from an {@link XMLStreamReader}.</li>
     *   <li>A custom stub implementation.</li>
     *   <li>A Mockito mock (already covered by the first test, but kept for completeness).</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => name=''{0}'', locationClass={2}")
    @MethodSource("locationProvider")
    void getLocation_WithDifferentLocationImplementations_ReturnsSameInstance(String name, Location providedLocation, Class<?> locationClass) {
        // Arrange: create a StaxEvent with the supplied location
        StaxEvent event = new StaxEvent(name, providedLocation);
        // When
        Location result = event.getLocation();
        // Then
        assertSame(providedLocation, result, () -> "StaxEvent#getLocation() should return the same instance of " + locationClass.getSimpleName());
    }
}
