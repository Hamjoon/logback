package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 * The test builds a tiny model tree (root + one child) and uses a filter that
 * accepts every model. The expected result is that the traversal processes both
 * the root and the child, therefore the returned count should be 2.
 */
public class DefaultProcessor_secondPhaseTraverse_8_STest {

    @Test
    public void testSecondPhaseTraverse() {
        // Arrange: create a mock Context and a DefaultProcessor instance
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

        // Build a simple model tree: root -> child
        NamedComponentModel root = new NamedComponentModel();
        root.setName("root");
        root.setType("rootType");

        NamedComponentModel child = new NamedComponentModel();
        child.setName("child");
        child.setType("childType");

        root.addChild(child); // attach child to root

        // ModelFilter that accepts every model
        ModelFilter acceptAllFilter = model -> true;

        // Act: invoke the method under test
        int processedCount = processor.secondPhaseTraverse(root, acceptAllFilter);

        // Assert: both root and child should have been processed
        assertEquals("The secondPhaseTraverse should process exactly two models (root + child).",
                     2, processedCount);
    }
}
