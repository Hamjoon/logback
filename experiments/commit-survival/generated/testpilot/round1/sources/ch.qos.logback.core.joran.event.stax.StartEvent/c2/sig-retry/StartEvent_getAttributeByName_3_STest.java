package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_STest {

    @Test
    public void testGetAttributeByName() {
        // Arrange – mock the collaborators required by the StartEvent constructor
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Location mockLocation = Mockito.mock(Location.class);

        // Create a list of Attribute objects that the StartEvent will iterate over
        List<Attribute> attributeList = new ArrayList<>();
        attributeList.add(new Attribute("existing", "value123"));
        // (no attribute for the name "absent")
        Iterator<Attribute> attributeIterator = attributeList.iterator();

        // The element name is not relevant for this test, any non‑null string works
        String elementName = "testElement";

        // Create the StartEvent with the prepared arguments
        StartEvent startEvent = new StartEvent(mockPath, elementName, attributeIterator, mockLocation);

        // Act & Assert – existing attribute should be returned correctly
        Attribute existingAttr = startEvent.getAttributeByName("existing");
        assertNotNull("Attribute 'existing' should be present", existingAttr);
        assertEquals("value123", existingAttr.getValue());

        // Act & Assert – unknown attribute should yield null
        Attribute absentAttr = startEvent.getAttributeByName("absent");
        assertNull("Attribute 'absent' should not be present", absentAttr);
    }
}
