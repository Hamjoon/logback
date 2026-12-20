package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributeList_Test {

    // -----------------------------------------------------------------------
    private static final String ELEMENT_NAME = "testElement";

    @Mock
    private Location // Mockito will initialise this mock
    mockLocation;

    private ElementPath elementPath;

    private List<Attribute> attributeList;

    private StartEvent startEvent;

    /**
     * Group: StartEvent.getAttributeList() - basic return behavior
     */
    @Nested
    class BasicReturnBehavior {

        @Test
        @DisplayName("attributes field never initialized (null) → getAttributeList returns null")
        void returnsNullWhenAttributesFieldIsNull() {
            // Arrange: force the internal field to null
            startEvent.attributes = null;
            // Act
            List<Attribute> result = startEvent.getAttributeList();
            // Assert
            assertNull(result, "When the internal 'attributes' field is null, the method should return null.");
        }

        @Test
        @DisplayName("attributes = empty list → returns empty list")
        void returnsEmptyListWhenAttributesEmpty() {
            // Arrange
            startEvent.attributes = new ArrayList<>();
            // Act
            List<Attribute> result = startEvent.getAttributeList();
            // Assert
            assertNotNull(result, "Returned list must not be null.");
            assertTrue(result.isEmpty(), "Returned list should be empty when internal list is empty.");
        }

        @Test
        @DisplayName("single attribute in list → returns list containing that instance")
        void returnsSingleAttributeInstance() {
            // Arrange
            Attribute mockAttr = mock(Attribute.class);
            startEvent.attributes = new ArrayList<>(Collections.singletonList(mockAttr));
            // Act
            List<Attribute> result = startEvent.getAttributeList();
            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertSame(mockAttr, result.get(0), "The returned list must contain the exact same Attribute instance.");
        }

        @Test
        @DisplayName("modifying returned list reflects in StartEvent.attributes")
        void modificationReflectedInInternalList() {
            // Arrange
            Attribute initial = mock(Attribute.class);
            startEvent.attributes = new ArrayList<>(Collections.singletonList(initial));
            // Act
            List<Attribute> returned = startEvent.getAttributeList();
            Attribute added = mock(Attribute.class);
            // modify via the returned reference
            returned.add(added);
            // Assert
            assertEquals(2, startEvent.attributes.size(), "Changes made to the returned list must affect the internal 'attributes' field.");
            assertTrue(startEvent.attributes.contains(added), "The newly added attribute should be present in the internal list.");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ----- 1. Prepare the ElementPath (can be empty) -----
        // empty path is sufficient for the test
        elementPath = new ElementPath();
        // ----- 2. Prepare a list of Attribute mocks -----
        Attribute attr1 = org.mockito.Mockito.mock(Attribute.class);
        Attribute attr2 = org.mockito.Mockito.mock(Attribute.class);
        attributeList = new ArrayList<>(Arrays.asList(attr1, attr2));
        // ----- 3. Build an iterator that the constructor will consume -----
        Iterator<Attribute> attributeIterator = attributeList.iterator();
        // ----- 4. Instantiate the class under test -----
        // The constructor is package‑private, but the test class resides in the same package,
        // so we can call it directly.
        startEvent = new StartEvent(elementPath, ELEMENT_NAME, attributeIterator, mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        startEvent = null;
        elementPath = null;
        attributeList = null;
    }

    static Stream<Arguments> basicBehaviorProvider() {
        Attribute a = mock(Attribute.class);
        return Stream.of(// case: null field → null
        Arguments.of(null, null, "null field returns null"), // case: empty list → empty list (size 0)
        Arguments.of(new ArrayList<>(), 0, "empty list returns empty list"), // case: single attribute
        Arguments.of(new ArrayList<>(Collections.singletonList(a)), new ArrayList<>(Collections.singletonList(a)), "single attribute list is returned unchanged"));
    }

    // -----------------------------------------------------------------------
    @Test
    void getAttributeList_returnsAllAttributesProvidedToConstructor() {
        // Act
        List<Attribute> result = startEvent.getAttributeList();
        // Assert
        assertNotNull(result, "The returned attribute list should never be null.");
        assertEquals(attributeList.size(), result.size(), "The size of the returned list should match the number of attributes supplied.");
        assertTrue(result.containsAll(attributeList), "The returned list should contain all attributes that were supplied.");
    }

    @Test
    void getAttributeList_returnsEmptyListWhenNoAttributesProvided() {
        // Arrange – create a StartEvent with an empty iterator
        Iterator<Attribute> emptyIterator = new ArrayList<Attribute>().iterator();
        StartEvent emptyAttrEvent = new StartEvent(new ElementPath(), ELEMENT_NAME, emptyIterator, mockLocation);
        // Act
        List<Attribute> result = emptyAttrEvent.getAttributeList();
        // Assert
        assertNotNull(result, "The returned list should never be null, even when no attributes are present.");
        assertTrue(result.isEmpty(), "The returned list should be empty when the constructor receives no attributes.");
    }

    /**
     * Group: StartEvent.getAttributeList() - multiple attributes order
     */
    @Test
    @DisplayName("list with three attributes preserves insertion order")
    void returnsAttributesInExactInsertionOrder() {
        // Arrange
        Attribute a1 = mock(Attribute.class);
        Attribute a2 = mock(Attribute.class);
        Attribute a3 = mock(Attribute.class);
        List<Attribute> ordered = new ArrayList<>(Arrays.asList(a1, a2, a3));
        startEvent.attributes = ordered;
        // Act
        List<Attribute> result = startEvent.getAttributeList();
        // Assert
        assertEquals(ordered, result, "The returned list must preserve the original insertion order.");
    }

    /**
     * Group: StartEvent.getAttributeList() - reference consistency across calls
     */
    @Test
    @DisplayName("multiple invocations return the same List instance")
    void sameInstanceReturnedOnRepeatedCalls() {
        // Arrange
        startEvent.attributes = new ArrayList<>(Arrays.asList(mock(Attribute.class)));
        // Act
        List<Attribute> first = startEvent.getAttributeList();
        List<Attribute> second = startEvent.getAttributeList();
        // Assert
        assertSame(first, second, "Subsequent calls must return the exact same List object (reference equality).");
    }

    /**
     * Group: StartEvent.getAttributeList() - immutable list handling
     */
    @Test
    @DisplayName("unmodifiable internal list propagates and throws on modification")
    void unmodifiableListBehavior() {
        // Arrange
        Attribute a = mock(Attribute.class);
        List<Attribute> mutable = new ArrayList<>(Collections.singletonList(a));
        startEvent.attributes = Collections.unmodifiableList(mutable);
        // Act
        List<Attribute> result = startEvent.getAttributeList();
        // Assert
        // The getter should return the exact same unmodifiable wrapper we set.
        assertSame(startEvent.attributes, result, "The returned list should be the same unmodifiable wrapper.");
        // Verify that attempts to modify the list fail.
        assertThrows(UnsupportedOperationException.class, () -> result.add(mock(Attribute.class)), "Adding to an unmodifiable list must throw UnsupportedOperationException.");
    }

    /**
     * Group: StartEvent.getAttributeList() - null element handling
     */
    @Test
    @DisplayName("list containing a single null element returns list with null")
    void listWithNullElementIsReturnedAsIs() {
        // Arrange
        startEvent.attributes = new ArrayList<>(Collections.singletonList(null));
        // Act
        List<Attribute> result = startEvent.getAttributeList();
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0), "The sole element of the returned list must be null.");
    }

    /**
     * Group: StartEvent.getAttributeList() - replacement of internal list
     */
    @Test
    @DisplayName("reassigning internal list is reflected by getter")
    void internalListReplacementIsVisible() {
        // Arrange – first list
        Attribute oldAttr = mock(Attribute.class);
        startEvent.attributes = new ArrayList<>(Collections.singletonList(oldAttr));
        // Act – replace internal list
        Attribute newAttr = mock(Attribute.class);
        startEvent.attributes = new ArrayList<>(Collections.singletonList(newAttr));
        // Assert
        List<Attribute> result = startEvent.getAttributeList();
        assertEquals(1, result.size());
        assertSame(newAttr, result.get(0), "Getter must reflect the newly assigned internal list.");
    }

    /**
     * Demonstrates a parameterized version for the basic return behavior cases.
     * Although individual @Test methods are clearer, this method shows an
     * alternative approach using {@link MethodSource}.
     */
    @ParameterizedTest(name = "{index} ⇒ {1}")
    @MethodSource("basicBehaviorProvider")
    void parameterizedBasicBehavior(List<Attribute> internalList, Object expected, String description) {
        // Arrange
        startEvent.attributes = internalList;
        // Act
        List<Attribute> result = startEvent.getAttributeList();
        // Assert according to expected type
        if (expected == null) {
            assertNull(result, description);
        } else if (expected instanceof Integer) {
            // expected size
            assertNotNull(result, description);
            assertEquals((int) expected, result.size(), description);
        } else if (expected instanceof List) {
            assertEquals(expected, result, description);
        } else if (expected instanceof Boolean) {
            // true means same instance across calls
            List<Attribute> second = startEvent.getAttributeList();
            assertSame(result, second, description);
        }
    }
}
