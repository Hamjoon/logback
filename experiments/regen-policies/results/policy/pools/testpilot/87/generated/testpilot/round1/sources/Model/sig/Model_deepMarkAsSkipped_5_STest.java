package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Model#deepMarkAsSkipped()}.
 */
public class Model_deepMarkAsSkipped_5_STest {

    @Test
    public void testDeepMarkAsSkipped() {
        // create a parent model and a child model
        Model parent = new Model();
        Model child = Mockito.spy(new Model());

        // attach the child to the parent – the concrete Model API provides a
        // getChildren() method that returns a mutable List<Model>.
        parent.getChildren().add(child);

        // invoke the method under test
        parent.deepMarkAsSkipped();

        // the parent itself must be marked as skipped
        assertTrue("Parent model should be marked as skipped", parent.isSkipped());

        // the child must also be marked as skipped (deep traversal)
        assertTrue("Child model should be marked as skipped", child.isSkipped());

        // verify that the child's deepMarkAsSkipped() was indeed called
        Mockito.verify(child, Mockito.times(1)).deepMarkAsSkipped();
    }
}
