package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    private static final String ELEMENT_NAME = "testElement";
    private static final String ATTR_NAME_1 = "attr1";
    private static final String ATTR_VALUE_1 = "value1";
    private static final String ATTR_NAME_2 = "attr2";
    private static final String ATTR_VALUE_2 = "value2";

    private Location mockLocation;
    private ElementPath elementPath;

    @Before
    public void setUp() {
        // mock a Location that returns fixed line/column numbers
        mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        // a simple ElementPath instance (empty is fine for most tests)
        elementPath = new ElementPath();
    }

    /**
     * Helper that creates a mock Attribute with the given local name and value.
     */
    private Attribute mockAttribute(String localName, String value) {
        Attribute attr = Mockito.mock(Attribute.class);
        QName qName = new QName(localName);
        Mockito.when(attr.getName()).thenReturn(qName);
        Mockito.when(attr.getValue()).thenReturn(value);
        return attr;
    }

    /**
     * Basic functionality test:
     * - constructor populates attributes list correctly
     * - getElementPath returns the supplied path
     * - getAttributeList returns a mutable list containing the given attributes
     */
    @Test
    public void testBasicConstructionAndAccessors() {
        List<Attribute> attrList = new ArrayList<>();
        attrList.add(mockAttribute(ATTR_NAME_1, ATTR_VALUE_1));
        attrList.add(mockAttribute(ATTR_NAME_2, ATTR_VALUE_2));
        Iterator<Attribute> iterator = attrList.iterator();

        StartEvent event = new StartEvent(elementPath, ELEMENT_NAME, iterator, mockLocation);

        // verify elementPath is stored
        assertSame("ElementPath should be the same instance passed to constructor",
                elementPath, event.getElementPath());

        // verify attribute list is not null and contains both attributes in order
        List<Attribute> returnedAttrs = event.getAttributeList();
        assertNotNull("Attribute list should not be null when iterator has elements", returnedAttrs);
        assertEquals("Attribute list size", 2, returnedAttrs.size());
        assertSame(attrList.get(0), returnedAttrs.get(0));
        assertSame(attrList.get(1), returnedAttrs.get(1));
    }

    /**
     * Test that getAttributeByName returns the correct attribute when it exists,
     * and returns null when the attribute name is not present.
     */
    @Test
    public void testGetAttributeByName() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(mockAttribute(ATTR_NAME_1, ATTR_VALUE_1));
        attrs.add(mockAttribute(ATTR_NAME_2, ATTR_VALUE_2));
        StartEvent event = new StartEvent(elementPath, ELEMENT_NAME, attrs.iterator(), mockLocation);

        // existing attribute
        Attribute found = event.getAttributeByName(ATTR_NAME_2);
        assertNotNull("Attribute should be found", found);
        assertEquals("Returned attribute should have the expected value",
                ATTR_VALUE_2, found.getValue());

        // non‑existing attribute
        assertNull("Non‑existing attribute should return null",
                event.getAttributeByName("nonexistent"));
    }

    /**
     * Edge case: constructor receives an empty iterator.
     * Expected behaviour – the internal attributes list stays null,
     * getAttributeList returns null, and getAttributeByName returns null.
     */
    @Test
    public void testEmptyAttributeIterator() {
        Iterator<Attribute> emptyIter = Collections.emptyIterator();
        StartEvent event = new StartEvent(elementPath, ELEMENT_NAME, emptyIter, mockLocation);

        assertNull("Attribute list should be null when no attributes are supplied",
                event.getAttributeList());

        assertNull("getAttributeByName should return null when attribute list is null",
                event.getAttributeByName(ATTR_NAME_1));
    }

    /**
     * Edge case: passing a null name to getAttributeByName should throw a NullPointerException
     * (the method calls name.equals(...)).
     */
    @Test(expected = NullPointerException.class)
    public void testGetAttributeByNameWithNullName() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(mockAttribute(ATTR_NAME_1, ATTR_VALUE_1));
        StartEvent event = new StartEvent(elementPath, ELEMENT_NAME, attrs.iterator(), mockLocation);

        // This call is expected to throw NPE
        event.getAttributeByName(null);
    }

    /**
     * Verify the toString implementation formats the string as:
     * "StartEvent(<elementName>)  [<line>,<column>]"
     */
    @Test
    public void testToStringFormatting() {
        StartEvent event = new StartEvent(elementPath, ELEMENT_NAME, Collections.emptyIterator(), mockLocation);
        String expected = "StartEvent(" + ELEMENT_NAME + ")  [10,20]";
        assertEquals("toString should follow the defined format", expected, event.toString());
    }

    /**
     * Additional edge case: ensure that the attribute list returned by getAttributeList
     * is the actual internal list (i.e., modifications affect the event).
     */
    @Test
    public void testAttributeListIsMutable() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(mockAttribute(ATTR_NAME_1, ATTR_VALUE_1));
        StartEvent event = new StartEvent(elementPath, ELEMENT_NAME, attrs.iterator(), mockLocation);

        List<Attribute> returned = event.getAttributeList();
        assertNotNull(returned);
        // modify the returned list
        returned.clear();
        // the internal state should reflect the change
        assertTrue("After clearing, the internal attribute list should be empty",
                event.getAttributeList().isEmpty());
    }
}
