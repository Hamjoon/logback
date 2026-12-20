package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_SBTest {

    @Test
    public void testGetAttributeByName() {
        // -----------------------------------------------------------------
        // 1. When the internal attribute list is null the method must return null
        // -----------------------------------------------------------------
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Location mockLocation = Mockito.mock(Location.class);
        // attributes iterator is null
        StartEvent eventWithNullAttrs = new StartEvent(mockPath, "anyElement", null, mockLocation);
        assertNull("Expected null when attributes iterator is null",
                eventWithNullAttrs.getAttributeByName("anyName"));

        // -----------------------------------------------------------------
        // 2. When an attribute with the requested local name exists it must be returned
        // -----------------------------------------------------------------
        // Mock an Attribute and its QName
        Attribute mockAttr = Mockito.mock(Attribute.class);
        QName mockQName = Mockito.mock(QName.class);
        Mockito.when(mockAttr.getName()).thenReturn(mockQName);
        Mockito.when(mockQName.getLocalPart()).thenReturn("targetName");

        // Build an iterator containing the mocked attribute
        List<Attribute> attrList = new ArrayList<>();
        attrList.add(mockAttr);
        Iterator<Attribute> attrIterator = attrList.iterator();

        // Create a StartEvent with the iterator
        StartEvent eventWithAttrs = new StartEvent(mockPath, "anyElement", attrIterator, mockLocation);

        // Verify that the correct attribute is returned
        assertSame("The attribute with matching name should be returned",
                mockAttr, eventWithAttrs.getAttributeByName("targetName"));

        // -----------------------------------------------------------------
        // 3. When no attribute matches the supplied name the method must return null
        // -----------------------------------------------------------------
        assertNull("Expected null when no attribute matches the name",
                eventWithAttrs.getAttributeByName("nonExistingName"));
    }
}
