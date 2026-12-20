package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link StatusBase#add(Status)}.
 *
 * The original test used {@code BasicStatus}, which is not available in the
 * compilation classpath for this kata.  Instead we create anonymous concrete
 * subclasses of {@link StatusBase} directly.
 */
public class StatusBase_add_1_STest {

    @Test
    public void testAdd() {
        // Arrange: create a parent status and a child status using anonymous
        // concrete subclasses of the abstract {@code StatusBase}.
        StatusBase parent = new StatusBase(Status.ERROR, "parent") {};
        StatusBase child  = new StatusBase(Status.INFO,  "child")  {};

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
