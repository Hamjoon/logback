package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.*;
import ch.qos.logback.core.joran.spi.ElementPath;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributeByName_Test {

    /**
     * Shared objects used by several test cases.
     */
    private ElementPath elementPath;

    private Location location;

    @BeforeEach
    void setupBeforeEach() {
        // ElementPath has a public no‑arg constructor.
        elementPath = new ElementPath();
        // Location is only needed for the constructor; we can mock it.
        location = mock(Location.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        clearInvocations(location);
    }

    /**
     * Helper that creates a {@link StartEvent} instance populated with the supplied
     * attributes. If {@code attrs} is {@code null} an empty iterator is used,
     * which results in an empty (non‑null) attribute list inside the event.
     */
    private StartEvent createStartEvent(List<Attribute> attrs) {
        Iterator<Attribute> iterator = (attrs == null) ? Collections.emptyIterator() : attrs.iterator();
        // The name argument is irrelevant for the tested method; any non‑null string works.
        return new StartEvent(elementPath, "dummyName", iterator, location);
    }

    @Test
    void getAttributeByName_returnsNullWhenAttributesFieldIsNull() {
        // GIVEN: a StartEvent whose internal attributes list has been forced to null.
        StartEvent event = createStartEvent(null);
        // The test class lives in the same package, therefore we can set the package‑private field directly.
        event.attributes = null;
        // WHEN
        Attribute result = event.getAttributeByName("anyName");
        // THEN
        assertNull(result, "Expected null when the internal attributes list is null");
    }

    @Test
    void getAttributeByName_returnsNullWhenNoMatchingAttribute() {
        // GIVEN: two attributes with names "first" and "second".
        Attribute attr1 = mock(Attribute.class);
        QName qName1 = mock(QName.class);
        when(attr1.getName()).thenReturn(qName1);
        when(qName1.getLocalPart()).thenReturn("first");
        Attribute attr2 = mock(Attribute.class);
        QName qName2 = mock(QName.class);
        when(attr2.getName()).thenReturn(qName2);
        when(qName2.getLocalPart()).thenReturn("second");
        List<Attribute> attrs = Arrays.asList(attr1, attr2);
        StartEvent event = createStartEvent(attrs);
        // WHEN: ask for a name that does not exist.
        Attribute result = event.getAttributeByName("nonExisting");
        // THEN
        assertNull(result, "Expected null when no attribute matches the supplied name");
    }

    @Test
    void getAttributeByName_returnsMatchingAttribute() {
        // GIVEN: two attributes, one of them named "target".
        Attribute matchingAttr = mock(Attribute.class);
        QName matchingQName = mock(QName.class);
        when(matchingAttr.getName()).thenReturn(matchingQName);
        when(matchingQName.getLocalPart()).thenReturn("target");
        Attribute otherAttr = mock(Attribute.class);
        QName otherQName = mock(QName.class);
        when(otherAttr.getName()).thenReturn(otherQName);
        when(otherQName.getLocalPart()).thenReturn("other");
        // Order is intentional to verify that the method scans the whole list.
        List<Attribute> attrs = Arrays.asList(otherAttr, matchingAttr);
        StartEvent event = createStartEvent(attrs);
        // WHEN
        Attribute result = event.getAttributeByName("target");
        // THEN
        assertNotNull(result, "Expected a non‑null attribute when a matching name exists");
        assertSame(matchingAttr, result, "Returned attribute should be the one with the matching name");
    }

    @Test
    void getAttributeByName_throwsNullPointerExceptionWhenNameIsNull() {
        // GIVEN: a StartEvent with a non‑null attribute list (content does not matter for this test).
        Attribute dummy = mock(Attribute.class);
        QName dummyQName = mock(QName.class);
        when(dummy.getName()).thenReturn(dummyQName);
        when(dummyQName.getLocalPart()).thenReturn("dummy");
        StartEvent event = createStartEvent(Collections.singletonList(dummy));
        // WHEN / THEN: passing null as the name should trigger NPE because the method calls name.equals(...).
        assertThrows(NullPointerException.class, () -> event.getAttributeByName(null), "Calling getAttributeByName(null) should throw NullPointerException");
    }
}