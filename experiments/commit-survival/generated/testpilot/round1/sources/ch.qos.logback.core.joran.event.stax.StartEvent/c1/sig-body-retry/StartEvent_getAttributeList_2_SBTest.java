package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.stax.Attribute;   // added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StartEvent_getAttributeList_2_SBTest {

    @Test
    public void testGetAttributeList() {
        // Arrange: create a path and a list of attributes
        ElementPath elementPath = new ElementPath();
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new Attribute("attr1", "value1"));
        attrs.add(new Attribute("attr2", "value2"));

        // Create the StartEvent with the prepared list
        StartEvent event = new StartEvent(elementPath, attrs);

        // Act: retrieve the attribute list from the event
        List<Attribute> result = event.getAttributeList();

        // Assert: the returned list should be the same instance and contain the expected data
        assertSame("The returned list should be the same instance supplied to the constructor", attrs, result);
        assertEquals("List size should match", 2, result.size());

        // Verify each attribute's name and value via getters
        assertEquals("attr1", result.get(0).getName());
        assertEquals("value1", result.get(0).getValue());
        assertEquals("attr2", result.get(1).getName());
        assertEquals("value2", result.get(1).getValue());

        // Additional Hamcrest verification for readability
        assertThat(result, Matchers.contains(
                Matchers.allOf(
                        Matchers.hasProperty("name", Matchers.is("attr1")),
                        Matchers.hasProperty("value", Matchers.is("value1"))
                ),
                Matchers.allOf(
                        Matchers.hasProperty("name", Matchers.is("attr2")),
                        Matchers.hasProperty("value", Matchers.is("value2"))
                )
        ));
    }
}
