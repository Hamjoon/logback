package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link StartEvent#getAttributeByName(String)}.
 */
public class StartEvent_getAttributeByName_3_SBTest {

    @Test
    public void testGetAttributeByName() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ElementPath required by the StartEvent constructor
        ElementPath mockPath = Mockito.mock(ElementPath.class);

        // mock an Attribute whose QName local part is "testAttr"
        Attribute mockAttr = Mockito.mock(Attribute.class);
        QName mockQName = Mockito.mock(QName.class);
        Mockito.when(mockAttr.getName()).thenReturn(mockQName);
        Mockito.when(mockQName.getLocalPart()).thenReturn("testAttr");

        // create a list containing the mocked attribute
        List<Attribute> attrList = new ArrayList<>();
        attrList.add(mockAttr);
        Iterator<Attribute> attrIterator = attrList.iterator();

        // mock a Location (can be null, but we provide a mock for completeness)
        Location mockLocation = Mockito.mock(Location.class);

        // instantiate the StartEvent with a non‑null attribute iterator
        StartEvent event = new StartEvent(mockPath, "testElement", attrIterator, mockLocation);

        // ----- act & assert ---------------------------------------------------
        // 1. attribute present – should return the same instance
        assertThat(event.getAttributeByName("testAttr"), Matchers.sameInstance(mockAttr));

        // 2. attribute absent – should return null
        assertNull(event.getAttributeByName("missingAttr"));

        // 3. internal attributes field set to null – should also return null
        Field attributesField = StartEvent.class.getDeclaredField("attributes");
        attributesField.setAccessible(true);
        attributesField.set(event, null);
        assertNull(event.getAttributeByName("testAttr"));
    }
}
