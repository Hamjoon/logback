package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributeList_Test {

    // ----- shared test fixtures ------------------------------------------------
    private static final String EVENT_NAME = "testEvent";

    // ----- per‑test fixtures ---------------------------------------------------
    @Mock
    Location // location is not used by the method under test
    mockLocation;

    // real instance – no behaviour to mock
    ElementPath elementPath;

    // the list we expect to retrieve
    List<Attribute> expectedAttributes;

    // iterator that feeds the constructor
    Iterator<Attribute> attributeIterator;

    // object under test
    StartEvent startEvent;

    @BeforeEach
    void setupBeforeEach() {
        // 1️⃣ Create a simple ElementPath (empty is fine for this test)
        elementPath = new ElementPath();
        // 2️⃣ Prepare two mock Attribute instances – they will be used by the default constructor call
        Attribute attr1 = mock(Attribute.class);
        Attribute attr2 = mock(Attribute.class);
        expectedAttributes = new ArrayList<>();
        expectedAttributes.add(attr1);
        expectedAttributes.add(attr2);
        // 3️⃣ Mock an Iterator that will return the two attributes and then finish
        attributeIterator = mock(Iterator.class);
        when(attributeIterator.hasNext()).thenReturn(// first call – attr1
        true).thenReturn(// second call – attr2
        true).thenReturn(// third call – end of iteration
        false);
        when(attributeIterator.next()).thenReturn(attr1).thenReturn(attr2);
        // 4️⃣ Instantiate the class under test – the constructor is package‑private,
        //    therefore we can call it directly because the test lives in the same package.
        startEvent = new StartEvent(elementPath, EVENT_NAME, attributeIterator, mockLocation);
    }

    // -------------------------------------------------------------------------
    @Test
    void getAttributeList_returnsListPopulatedByConstructor() {
        // When
        List<Attribute> actual = startEvent.getAttributeList();
        // Then
        assertNotNull(actual, "The attribute list should never be null");
        assertEquals(expectedAttributes.size(), actual.size(), "The size of the returned list should match the number of supplied attributes");
        // Verify order and identity
        assertSame(expectedAttributes.get(0), actual.get(0), "First attribute should be the first one supplied to the iterator");
        assertSame(expectedAttributes.get(1), actual.get(1), "Second attribute should be the second one supplied to the iterator");
    }

    // -------------------------------------------------------------------------
    @Test
    void getAttributeList_whenAttributesNeverInitialized_returnsNull() {
        // Simulate the situation where the internal field was never set.
        startEvent.attributes = null;
        // When
        List<Attribute> actual = startEvent.getAttributeList();
        // Then
        assertNull(actual, "When 'attributes' is null the method should return null");
    }

    @Test
    void getAttributeList_whenAttributesExplicitlyEmpty_returnsEmptyList() {
        // Set the internal list to an empty ArrayList.
        startEvent.attributes = new ArrayList<>();
        // When
        List<Attribute> actual = startEvent.getAttributeList();
        // Then
        assertNotNull(actual, "The returned list should not be null even if it is empty");
        assertTrue(actual.isEmpty(), "The list should be empty");
    }

    @Test
    void getAttributeList_whenAttributesContainTwoElements_returnsSameInstances() {
        // Replace the internal list with a fresh list that contains the two mock attributes.
        startEvent.attributes = new ArrayList<>(expectedAttributes);
        // When
        List<Attribute> actual = startEvent.getAttributeList();
        // Then
        assertEquals(2, actual.size(), "The list should contain exactly two elements");
        assertSame(expectedAttributes.get(0), actual.get(0), "First element must be the same instance");
        assertSame(expectedAttributes.get(1), actual.get(1), "Second element must be the same instance");
    }

    @Test
    void getAttributeList_modificationsAreReflectedInInternalState() {
        // Initialise with two attributes.
        startEvent.attributes = new ArrayList<>(expectedAttributes);
        // Obtain the list reference and modify it.
        List<Attribute> returned = startEvent.getAttributeList();
        Attribute newAttr = mock(Attribute.class);
        // external modification
        returned.add(newAttr);
        // The internal state must see the new element.
        List<Attribute> afterModification = startEvent.getAttributeList();
        assertEquals(3, afterModification.size(), "After adding an element via the returned list, the internal list size should be 3");
        assertSame(newAttr, afterModification.get(2), "The newly added attribute must be present in the internal list");
    }

    @Test
    void getAttributeList_removalIsReflectedInInternalState() {
        // Initialise with two attributes.
        startEvent.attributes = new ArrayList<>(expectedAttributes);
        // Obtain the list reference and remove one element.
        List<Attribute> returned = startEvent.getAttributeList();
        // external removal
        returned.remove(0);
        // The internal state must reflect the removal.
        List<Attribute> afterRemoval = startEvent.getAttributeList();
        assertEquals(1, afterRemoval.size(), "After removing an element via the returned list, the internal list size should be 1");
        assertSame(expectedAttributes.get(1), afterRemoval.get(0), "The remaining element must be the second original attribute");
    }

    @Test
    void getAttributeList_multipleCallsReturnSameReference() {
        // When
        List<Attribute> firstCall = startEvent.getAttributeList();
        List<Attribute> secondCall = startEvent.getAttributeList();
        // Then
        assertSame(firstCall, secondCall, "Repeated invocations must return the exact same List instance (no defensive copy)");
    }
}
