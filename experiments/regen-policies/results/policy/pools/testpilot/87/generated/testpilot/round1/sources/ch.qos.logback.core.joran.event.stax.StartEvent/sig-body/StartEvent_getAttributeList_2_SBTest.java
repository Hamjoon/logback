package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.*;

public class StartEvent_getAttributeList_2_SBTest {

    @Test
    public void testGetAttributeList() {
        // Arrange: create a mock ElementPath (its behaviour is irrelevant for this test)
        ElementPath mockPath = Mockito.mock(ElementPath.class);

        // Create a couple of Attribute instances
        Attribute attr1 = new Attribute("firstName", "John");
        Attribute attr2 = new Attribute("lastName", "Doe");

        // Put them into a list that will be supplied to the StartEvent constructor
        List<Attribute> expectedAttributes = Arrays.asList(attr1, attr2);

        // Act: instantiate the StartEvent with the mock path and the attribute list
        StartEvent startEvent = new StartEvent(mockPath, expectedAttributes);

        // Retrieve the attribute list from the event
        List<Attribute> actualAttributes = startEvent.getAttributeList();

        // Assert: the returned list should be the exact same instance that was passed in
        assertThat(actualAttributes, sameInstance(expectedAttributes));

        // Additionally, verify the content of the list to guard against accidental copying
        assertEquals(2, actualAttributes.size());
        assertEquals("firstName", actualAttributes.get(0).getName());
        assertEquals("John", actualAttributes.get(0).getValue());
        assertEquals("lastName", actualAttributes.get(1).getName());
        assertEquals("Doe", actualAttributes.get(1).getValue());
    }
}
