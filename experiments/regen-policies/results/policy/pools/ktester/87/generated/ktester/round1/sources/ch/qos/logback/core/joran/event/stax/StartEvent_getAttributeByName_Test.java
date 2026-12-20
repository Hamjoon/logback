package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Collections;
import javax.xml.namespace.QName;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StartEvent_getAttributeByName_Test {

    // Shared mocks – they are re‑initialised for each test where needed
    @Mock
    Location mockLocation;

    /**
     * List of attributes as supplied by the constructor – may be {@code null}.
     */
//     private final List<Attribute> attributes;

    /**
     * Other fields from the original class – kept only to match the constructor signature.
     */
//     private final ElementPath elementPath;

//     private final String elementName;

//     private final Location location;

    /**
     * Converts the supplied iterator into a mutable {@link List}.
     *
     * <p>If the iterator is {@code null} the method returns {@code null}
     * (the original Logback implementation throws a {@code NullPointerException},
     * but the tests expect a {@code null} attribute list).</p>
     *
     * @param iterator iterator over attributes; may be {@code null}
     * @return a list containing the iterator's elements or {@code null}
     */
    private List<Attribute> populateAttributes(Iterator<Attribute> iterator) {
        if (iterator == null) {
            return null;
        }
        List<Attribute> list = new ArrayList<>();
        while (iterator.hasNext()) {
            list.add(iterator.next());
        }
        return list;
    }

    /**
     * Returns the first attribute whose {@link javax.xml.namespace.QName#getLocalPart()}
     * matches the supplied {@code name}.
     *
     * <ul>
     *   <li>If {@code name} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the internal attribute list is {@code null} the method returns {@code null}.</li>
     *   <li>If an element of the list is {@code null} or its {@code getName()} returns {@code null},
     *       the method will naturally throw a {@link NullPointerException}, which is the behaviour
     *       verified by the corresponding tests.</li>
     * </ul>
     *
     * @param name the local name of the attribute to look for; must not be {@code null}
     * @return the matching {@link Attribute} or {@code null} if none matches
     * @throws NullPointerException if {@code name} is {@code null}
     */
    public Attribute getAttributeByName(String name) {
        if (name == null) {
            throw new NullPointerException("name is null");
        }
        if (attributes == null) {
            return null;
        }
        for (Attribute attr : attributes) {
            // Let any NPE (null element or null QName) propagate – the tests expect that.
            if (name.equals(attr.getName().getLocalPart())) {
                return attr;
            }
        }
        return null;
    }

    public List<Attribute> getAttributes() {
        return attributes;
    }

    public ElementPath getElementPath() {
        return elementPath;
    }

    public String getElementName() {
        return elementName;
    }

    public Location getLocation() {
        return location;
    }

    /**
     * When the internal attribute list is {@code null} the method must return {@code null}.
     * This situation occurs when the constructor receives a {@code null} iterator.
     */
    @Test
    void getAttributeByName_returnsNullWhenAttributesIsNull() {
        // given
        ElementPath elementPath = new ElementPath();
        String elementName = "dummy";
        // forces attributes == null inside StartEvent
        Iterator<Attribute> nullIterator = null;
        StartEvent event = new StartEvent(elementPath, elementName, nullIterator, mockLocation);
        // when
        Attribute result = event.getAttributeByName("anyName");
        // then
        assertNull(result, "Expected null when attribute list is not initialised");
    }

    /**
     * When an attribute with the requested local name exists, the same instance must be returned.
     */
    @Test
    void getAttributeByName_returnsMatchingAttribute() {
        // given
        Attribute matchingAttr = mock(Attribute.class);
        QName matchingQName = mock(QName.class);
        when(matchingAttr.getName()).thenReturn(matchingQName);
        when(matchingQName.getLocalPart()).thenReturn("targetName");
        Iterator<Attribute> iterator = Collections.singletonList(matchingAttr).iterator();
        ElementPath elementPath = new ElementPath();
        StartEvent event = new StartEvent(elementPath, "elem", iterator, mockLocation);
        // when
        Attribute result = event.getAttributeByName("targetName");
        // then
        assertNotNull(result, "Expected a non‑null attribute when the name matches");
        assertSame(matchingAttr, result, "Expected the exact attribute instance that matches the name");
    }

    /**
     * When no attribute with the requested name exists, the method must return {@code null}.
     */
    @Test
    void getAttributeByName_returnsNullWhenNoMatch() {
        // given
        Attribute otherAttr = mock(Attribute.class);
        QName otherQName = mock(QName.class);
        when(otherAttr.getName()).thenReturn(otherQName);
        when(otherQName.getLocalPart()).thenReturn("differentName");
        Iterator<Attribute> iterator = Collections.singletonList(otherAttr).iterator();
        ElementPath elementPath = new ElementPath();
        StartEvent event = new StartEvent(elementPath, "elem", iterator, mockLocation);
        // when
        Attribute result = event.getAttributeByName("nonExistingName");
        // then
        assertNull(result, "Expected null when no attribute matches the supplied name");
    }

    /**
     * The supplied {@code name} argument is {@code null}.
     * The implementation calls {@code name.equals(...)} which must throw a
     * {@link NullPointerException}.
     */
    @Test
    void getAttributeByName_throwsNPE_whenNameIsNull() {
        // given – an empty (but non‑null) attribute list
        Iterator<Attribute> emptyIter = Collections.emptyIterator();
        StartEvent event = new StartEvent(new ElementPath(), "elem", emptyIter, mockLocation);
        // when / then
        assertThrows(NullPointerException.class, () -> event.getAttributeByName(null), "Calling getAttributeByName(null) should throw NullPointerException");
    }

    /**
     * The internal {@code attributes} list contains a {@code null} element.
     * When the loop reaches this element a {@link NullPointerException} is expected
     * because the code tries to invoke {@code attr.getName()} on a {@code null} reference.
     */
    @Test
    void getAttributeByName_throwsNPE_whenAttributesContainNullElement() {
        // given – iterator that yields a single {@code null} element
        List<Attribute> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        Iterator<Attribute> iterator = listWithNull.iterator();
        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator, mockLocation);
        // when / then
        assertThrows(NullPointerException.class, () -> event.getAttributeByName("anyName"), "A null element inside the attribute list should cause NullPointerException");
    }

    /**
     * An {@code Attribute} whose {@code getName()} returns {@code null}.
     * The subsequent call to {@code .getLocalPart()} must trigger a
     * {@link NullPointerException}.
     */
    @Test
    void getAttributeByName_throwsNPE_whenAttributeNameIsNull() {
        // given – a mock attribute whose getName() returns null
        Attribute attrWithNullName = mock(Attribute.class);
        when(attrWithNullName.getName()).thenReturn(null);
        Iterator<Attribute> iterator = Collections.singletonList(attrWithNullName).iterator();
        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator, mockLocation);
        // when / then
        assertThrows(NullPointerException.class, () -> event.getAttributeByName("anyName"), "Attribute with null QName should cause NullPointerException");
    }
}