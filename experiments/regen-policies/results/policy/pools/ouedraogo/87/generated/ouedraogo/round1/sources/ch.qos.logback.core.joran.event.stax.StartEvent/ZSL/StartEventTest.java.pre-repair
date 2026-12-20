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
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    private Location mockLocation;

    @Before
    public void setUp() {
        // common mock for location used in several tests
        mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(7);
    }

    /**
     * Verify that when the attribute iterator is empty the internal attribute list stays {@code null}
     * and lookup methods behave correctly.
     */
    @Test
    public void testConstructorWithoutAttributes() {
        Iterator<Attribute> emptyIter = Collections.emptyIterator();
        ElementPath path = new ElementPath(); // empty path

        StartEvent ev = new StartEvent(path, "emptyElement", emptyIter, mockLocation);

        // attributes list should be null because no attribute was added
        assertNull("Attribute list must be null when no attributes are supplied", ev.getAttributeList());

        // lookup by name must return null as there is no attribute list
        assertNull("Lookup on null attribute list must return null", ev.getAttributeByName("any"));

        // element path must be the one supplied
        assertSame("ElementPath instance must be the same as supplied", path, ev.getElementPath());

        // name inherited from StaxEvent
        assertEquals("emptyElement", ev.getName());

        // location must be the mock we passed
        assertSame(mockLocation, ev.getLocation());
    }

    /**
     * Verify that a non‑empty iterator populates the internal list,
     * that the list is returned unchanged, and that attribute lookup works.
     */
    @Test
    public void testConstructorWithAttributesAndLookup() {
        // Create two attribute mocks with distinct local names
        Attribute attr1 = createAttributeMock("attrOne");
        Attribute attr2 = createAttributeMock("attrTwo");

        List<Attribute> attrs = new ArrayList<>();
        attrs.add(attr1);
        attrs.add(attr2);
        Iterator<Attribute> iterator = attrs.iterator();

        ElementPath path = new ElementPath(Collections.singletonList("root"));

        StartEvent ev = new StartEvent(path, "parent", iterator, mockLocation);

        // The internal list should contain exactly the two attributes in order
        List<Attribute> returned = ev.getAttributeList();
        assertNotNull("Attribute list must not be null when attributes are supplied", returned);
        assertEquals("Attribute list size must match supplied attributes", 2, returned.size());
        assertSame(attr1, returned.get(0));
        assertSame(attr2, returned.get(1));

        // Successful lookup
        Attribute found = ev.getAttributeByName("attrTwo");
        assertSame("Lookup must return the correct attribute instance", attr2, found);

        // Unsuccessful lookup
        assertNull("Lookup for non‑existent attribute must return null", ev.getAttributeByName("missing"));
    }

    /**
     * Verify the {@code toString()} representation follows the expected pattern.
     */
    @Test
    public void testToStringFormatting() {
        // Use a different mock location to verify values are reflected
        Location loc = Mockito.mock(Location.class);
        Mockito.when(loc.getLineNumber()).thenReturn(10);
        Mockito.when(loc.getColumnNumber()).thenReturn(20);

        StartEvent ev = new StartEvent(new ElementPath(), "myElement", Collections.emptyIterator(), loc);

        String txt = ev.toString();
        assertThat("toString must start with class name and element name",
                txt, startsWith("StartEvent(myElement)"));
        assertThat("toString must contain line and column numbers",
                txt, containsString("[10,20]"));
    }

    /**
     * Helper method to create a Mockito mock of {@link Attribute}
     * that returns a real {@link QName} with the supplied local part.
     */
    private Attribute createAttributeMock(String localName) {
        Attribute attr = Mockito.mock(Attribute.class);
        QName qName = new QName(localName);
        Mockito.when(attr.getName()).thenReturn(qName);
        return attr;
    }
}
