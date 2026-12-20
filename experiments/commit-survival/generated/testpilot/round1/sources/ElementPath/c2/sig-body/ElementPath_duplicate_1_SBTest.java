package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementPath_duplicate_1_SBTest {

    @Test
    public void testDuplicate() {
        // Arrange: create an ElementPath and populate its part list
        ElementPath original = new ElementPath();
        original.partList.add("first");
        original.partList.add("second");

        // Act: duplicate the original
        ElementPath duplicate = original.duplicate();

        // Assert: the duplicate is a different object
        assertNotSame("duplicate should be a different instance", original, duplicate);

        // Assert: the internal list is also a different object
        assertNotSame("partList should be a different list instance", original.partList, duplicate.partList);

        // Assert: the content of the lists is equal
        assertEquals("duplicate should contain the same parts as original", original.partList, duplicate.partList);

        // Mutate the original and verify the duplicate is unaffected
        original.partList.add("third");
        assertThat("duplicate should not reflect changes made to original after duplication",
                duplicate.partList, not(hasItem("third")));
    }
}
