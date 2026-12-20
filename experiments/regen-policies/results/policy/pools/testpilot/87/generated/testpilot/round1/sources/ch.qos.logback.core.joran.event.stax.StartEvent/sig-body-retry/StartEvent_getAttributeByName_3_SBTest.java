package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link StartEvent#getAttributeByName(String)}.
 */
public class StartEvent_getAttributeByName_3_SBTest {

    @Test
    public void testGetAttributeByName() {
        // ----- scenario 1: attributes iterator is null -----
        ElementPath dummyPath = Mockito.mock(ElementPath.class);
        Location dummyLocation = Mockito.mock(Location.class);
        // element name can be any non‑null string; it is not used by the method under test
        StartEvent eventWithNullAttrs = new StartEvent(dummyPath, "elem", null, dummyLocation);
        assertNull("When attributes are null the method should return null",
                eventWithNullAttrs.getAttributeByName("anyName"));

        // ----- scenario 2: attribute with matching name exists -----
        // create a mock Attribute whose QName local part is "myAttr"
        Attribute matchingAttr = Mockito.mock(Attribute.class);
        QName matchingName = new QName("myAttr");
        Mockito.when(matchingAttr.getName()).thenReturn(matchingName);

        // create another attribute that does NOT match
        Attribute nonMatchingAttr = Mockito.mock(Attribute.class);
        QName otherName = new QName("otherAttr");
        Mockito.when(nonMatchingAttr.getName()).thenReturn(otherName);

        List<Attribute> attrs = new ArrayList<>();
        attrs.add(nonMatchingAttr); // order does not matter for the test
        attrs.add(matchingAttr);

        Iterator<Attribute> attrIterator = attrs.iterator();

        StartEvent eventWithAttrs = new StartEvent(dummyPath, "elem", attrIterator, dummyLocation);

        // should retrieve the matching attribute
        assertSame("Should return the attribute whose local name matches the argument",
                matchingAttr,
                eventWithAttrs.getAttributeByName("myAttr"));

        // ----- scenario 3: attribute name not present -----
        assertNull("When no attribute matches the name the method should return null",
                eventWithAttrs.getAttributeByName("nonExisting"));
    }
}
