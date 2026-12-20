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
        // Arrange: create a dummy element path and a list of attributes
        ElementPath elementPath = new ElementPath(); // empty path is fine for this test

        Attribute attr1 = new Attribute("name1", "value1");
        Attribute attr2 = new Attribute("name2", "value2");
        List<Attribute> expectedAttrs = new ArrayList<>();
        expectedAttrs.add(attr1);
        expectedAttrs.add(attr2);

        // Act: create the StartEvent and retrieve the attribute list
        StartEvent event = new StartEvent(elementPath, expectedAttrs);
        List<Attribute> actualAttrs = event.getAttributeList();

        // Assert: the returned list contains the same attributes in the same order
        assertThat(actualAttrs, Matchers.contains(attr1, attr2));
        assertEquals(2, actualAttrs.size());
        assertSame(attr1, actualAttrs.get(0));
        assertSame(attr2, actualAttrs.get(1));
    }
}
