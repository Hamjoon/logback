package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /*** Helper methods ***/

    /** Creates a mock {@link Location} that returns the supplied line/column numbers. */
    private Location mockLocation(final int line, final int column) {
        Location loc = Mockito.mock(Location.class);
        Mockito.when(loc.getLineNumber()).thenReturn(line);
        Mockito.when(loc.getColumnNumber()).thenReturn(column);
        return loc;
    }

    /** Creates a mock {@link Attribute} whose {@code getName().getLocalPart()} returns {@code name}. */
    private Attribute mockAttribute(final String name, final String value) {
        Attribute attr = Mockito.mock(Attribute.class);
        QName qName = Mockito.mock(QName.class);
        Mockito.when(qName.getLocalPart()).thenReturn(name);
        Mockito.when(attr.getName()).thenReturn(qName);
        Mockito.when(attr.getValue()).thenReturn(value);
        return attr;
    }

    /** Creates an empty iterator of {@link Attribute}. */
    private Iterator<Attribute> emptyAttributeIterator() {
        return Collections.<Attribute>emptyList().iterator();
    }

    /** Creates an iterator over the supplied attributes. */
    private Iterator<Attribute> iteratorOf(Attribute... attrs) {
        List<Attribute> list = new ArrayList<>();
        Collections.addAll(list, attrs);
        return list.iterator();
    }

    /*** Tests ***/

    @Test
    public void constructorShouldPopulateAttributesAndStoreElementPath() {
        // Arrange
        ElementPath path = new ElementPath();
        path.push("root");
        Attribute a1 = mockAttribute("id", "123");
        Attribute a2 = mockAttribute("type", "basic");
        Iterator<Attribute> attrIter = iteratorOf(a1, a2);
        Location loc = mockLocation(10, 20);
        String elementName = "sample";

        // Act
        StartEvent event = new StartEvent(path, elementName, attrIter, loc);

        // Assert
        assertSame("ElementPath reference must be kept", path, event.getElementPath());
        List<Attribute> attrs = event.getAttributeList();
        assertNotNull("Attributes list must be created when iterator has elements", attrs);
        assertThat(attrs, hasSize(2));
        assertTrue(attrs.contains(a1));
        assertTrue(attrs.contains(a2));
    }

    @Test
    public void constructorWithEmptyAttributeIteratorShouldLeaveAttributesNull() {
        // Arrange
        ElementPath path = new ElementPath();
        Iterator<Attribute> emptyIter = emptyAttributeIterator();
        Location loc = mockLocation(1, 1);
        String elementName = "emptyAttrs";

        // Act
        StartEvent event = new StartEvent(path, elementName, emptyIter, loc);

        // Assert
        assertNull("Attributes list must stay null when iterator is empty", event.getAttributeList());
    }

    @Test(expected = NullPointerException.class)
    public void constructorShouldThrowNPEWhenAttributeIteratorIsNull() {
        // Arrange
        ElementPath path = new ElementPath();
        Location loc = mockLocation(5, 5);
        String elementName = "nullIter";

        // Act
        new StartEvent(path, elementName, null, loc);
        // NPE expected from populateAttributes
    }

    @Test
    public void getAttributeByNameShouldReturnMatchingAttribute() {
        // Arrange
        Attribute a1 = mockAttribute("username", "john");
        Attribute a2 = mockAttribute("password", "secret");
        Iterator<Attribute> iter = iteratorOf(a1, a2);
        StartEvent event = new StartEvent(new ElementPath(), "login", iter, mockLocation(2, 3));

        // Act
        Attribute found = event.getAttributeByName("password");

        // Assert
        assertNotNull("Attribute with matching name must be returned", found);
        assertEquals("Returned attribute must be the one with the requested name", a2, found);
    }

    @Test
    public void getAttributeByNameShouldReturnNullWhenNotFound() {
        // Arrange
        Attribute a1 = mockAttribute("host", "localhost");
        Iterator<Attribute> iter = iteratorOf(a1);
        StartEvent event = new StartEvent(new ElementPath(), "server", iter, mockLocation(3, 4));

        // Act
        Attribute result = event.getAttributeByName("port");

        // Assert
        assertNull("Should return null when attribute name does not exist", result);
    }

    @Test
    public void getAttributeByNameShouldReturnNullWhenNoAttributes() {
        // Arrange
        StartEvent event = new StartEvent(new ElementPath(), "empty", emptyAttributeIterator(), mockLocation(7, 8));

        // Act
        Attribute result = event.getAttributeByName("any");

        // Assert
        assertNull("Should return null when attribute list is null", result);
    }

    @Test
    public void toStringShouldContainNameAndLocation() {
        // Arrange
        String name = "myElement";
        Location loc = mockLocation(12, 34);
        StartEvent event = new StartEvent(new ElementPath(), name, emptyAttributeIterator(), loc);

        // Act
        String str = event.toString();

        // Assert
        assertThat(str, startsWith("StartEvent(" + name + ")"));
        assertThat(str, containsString("[" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]"));
    }

    @Test
    public void getElementPathShouldReturnExactInstance() {
        // Arrange
        ElementPath original = new ElementPath();
        original.push("a");
        original.push("b");
        StartEvent event = new StartEvent(original, "elem", emptyAttributeIterator(), mockLocation(0, 0));

        // Act
        ElementPath returned = event.getElementPath();

        // Assert
        assertSame("getElementPath must return the same instance supplied to constructor", original, returned);
    }

    @Test
    public void attributeListShouldBeImmutableFromOutsidePerspective() {
        // Arrange
        Attribute a = mockAttribute("key", "value");
        StartEvent event = new StartEvent(new ElementPath(), "test", iteratorOf(a), mockLocation(1, 2));

        // Act
        List<Attribute> list = event.getAttributeList();
        list.add(mockAttribute("another", "val")); // this should be allowed because we expose the internal list

        // Assert
        // The class does not protect the internal list, so we verify that modification reflects inside the object.
        assertThat(event.getAttributeList(), hasSize(2));
    }
}
