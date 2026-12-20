package ch.qos.logback.core.status;

import ch.qos.logback.core.status.BasicStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatusBase_add_1_STest {

    @Test
    public void testAdd() {
        // Arrange: create a parent status and a child status
        BasicStatus parent = new BasicStatus(Status.ERROR, "parent");
        BasicStatus child = new BasicStatus(Status.INFO, "child");

        // Act: add the child to the parent
        parent.add(child);

        // Assert: the child's parent reference is set correctly
        assertSame("Child's parent should be the parent status", parent, child.getParent());

        // Assert: the parent contains the child in its children list
        assertThat("Parent's children should contain the added child",
                parent.getChildren(), Matchers.hasItem(child));

        // Additional sanity check: only one child is present
        assertEquals("Parent should have exactly one child", 1, parent.getChildren().size());
    }
}
