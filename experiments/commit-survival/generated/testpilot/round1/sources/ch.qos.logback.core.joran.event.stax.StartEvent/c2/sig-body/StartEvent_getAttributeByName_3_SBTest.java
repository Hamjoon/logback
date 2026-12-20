package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_SBTest {

    @Test
    public void testGetAttributeByName() {
        // -----------------------------------------------------------------
        // 1. When the internal attribute list is null the method must return null
        // -----------------------------------------------------------------
        StartEvent event = new StartEvent();
        assertNull("Expected null when attributes list is null", event.getAttributeByName("anyName"));

        // -----------------------------------------------------------------
        // 2. When an attribute with the requested local name exists it must be returned
        // -----------------------------------------------------------------
        // Mock an Attribute and its QName
        Attribute mockAttr = Mockito.mock(Attribute.class);
        QName mockQName = Mockito.mock(QName.class);
        Mockito.when(mockAttr.getName()).thenReturn(mockQName);
        Mockito.when(mockQName.getLocalPart()).thenReturn("targetName");

        // Populate the event's attribute list
        List<Attribute> attrList = new ArrayList<>();
        attrList.add(mockAttr);
        // StartEvent (via its superclass StaxEventBase) provides a public setter
        event.setAttributes(attrList);

        // Verify that the correct attribute is returned
        assertSame("The attribute with matching name should be returned",
                mockAttr, event.getAttributeByName("targetName"));

        // -----------------------------------------------------------------
        // 3. When no attribute matches the supplied name the method must return null
        // -----------------------------------------------------------------
        assertNull("Expected null when no attribute matches the name",
                event.getAttributeByName("nonExistingName"));
    }
}
