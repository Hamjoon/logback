package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.event.stax.Attribute;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StartEvent#getAttributeList()}.
 */
public class StartEvent_getAttributeList_2_STest {

    @Test
    public void testGetAttributeList() {
        // Prepare a list of attributes
        Attribute attr1 = new Attribute("firstName", "John");
        Attribute attr2 = new Attribute("lastName", "Doe");
        List<Attribute> originalList = new ArrayList<>();
        originalList.add(attr1);
        originalList.add(attr2);

        // Create a StartEvent with a dummy ElementPath (can be empty)
        ElementPath elementPath = new ElementPath(); // default, empty path
        StartEvent startEvent = new StartEvent(elementPath, originalList);

        // Retrieve the attribute list from the event
        List<Attribute> retrievedList = startEvent.getAttributeList();

        // Verify that the returned list contains exactly the attributes we supplied,
        // in the same order.
        assertThat(retrievedList, Matchers.contains(attr1, attr2));

        // Verify that the returned list is the same instance that was passed to the constructor.
        // (StartEvent does not make a defensive copy of the list.)
        assertSame("The attribute list should be the same instance supplied to the constructor",
                originalList, retrievedList);
    }
}
