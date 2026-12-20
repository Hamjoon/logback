package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StartEvent#getAttributeList()}.
 */
public class StartEvent_getAttributeList_2_SBTest {

    @Test
    public void testGetAttributeList() {
        // Arrange: create a mock ElementPath and a list of attributes
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        List<Attribute> expectedAttributes = new ArrayList<>();
        expectedAttributes.add(new Attribute("first", "one"));
        expectedAttributes.add(new Attribute("second", "two"));

        // Act: instantiate the StartEvent with the prepared data
        StartEvent event = new StartEvent(mockPath, "sampleElement", expectedAttributes);
        List<Attribute> actualAttributes = event.getAttributeList();

        // Assert: the returned list is the same instance and contains the expected data
        assertThat(actualAttributes, is(expectedAttributes));
        assertEquals(2, actualAttributes.size());
        assertEquals("first", actualAttributes.get(0).getName());
        assertEquals("one", actualAttributes.get(0).getValue());
        assertEquals("second", actualAttributes.get(1).getName());
        assertEquals("two", actualAttributes.get(1).getValue());
    }
}
