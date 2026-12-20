package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.stax.Attribute;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StartEvent#getAttributeList()}.
 */
public class StartEvent_getAttributeList_2_STest {

    @Test
    public void testGetAttributeList() {
        // ----- arrange -------------------------------------------------------
        // an (empty) element path – the concrete value is irrelevant for this test
        ElementPath elementPath = new ElementPath();

        // build a list of attributes that will be supplied to the StartEvent
        List<Attribute> suppliedAttributes = new ArrayList<>();
        suppliedAttributes.add(new Attribute("first", "value1"));
        suppliedAttributes.add(new Attribute("second", "value2"));

        // create the event under test
        StartEvent event = new StartEvent(elementPath, suppliedAttributes);

        // ----- act -----------------------------------------------------------
        List<Attribute> returnedAttributes = event.getAttributeList();

        // ----- assert --------------------------------------------------------
        // the list must contain exactly the two attributes we added
        assertEquals("Unexpected number of attributes", 2, returnedAttributes.size());

        // verify the first attribute
        Attribute a0 = returnedAttributes.get(0);
        assertEquals("first", a0.getName());
        assertEquals("value1", a0.getValue());

        // verify the second attribute
        Attribute a1 = returnedAttributes.get(1);
        assertEquals("second", a1.getName());
        assertEquals("value2", a1.getValue());
    }
}
