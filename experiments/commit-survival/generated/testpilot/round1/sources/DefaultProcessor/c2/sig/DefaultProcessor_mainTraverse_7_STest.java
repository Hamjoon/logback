package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DefaultProcessor_mainTraverse_7_STest {

    @Test
    public void testMainTraverse() {
        // ------------------------------------------------------------
        // 1. Build a tiny model tree: root -> child
        // ------------------------------------------------------------
        NamedComponentModel root = new NamedComponentModel();
        root.setName("root");

        NamedComponentModel child = new NamedComponentModel();
        child.setName("child");

        // attach child to root
        root.addChild(child);

        // ------------------------------------------------------------
        // 2. Create a ModelFilter that ACCEPTs the root and DENYs the child.
        //    The filter also records how many times it has been invoked.
        // ------------------------------------------------------------
        final List<Model> visited = new ArrayList<>();

        ModelFilter filter = new ModelFilter() {
            @Override
            public FilterReply decide(Model model) {
                visited.add(model);
                // Accept the root, deny everything else
                return "root".equals(((NamedComponentModel) model).getName())
                        ? FilterReply.ACCEPT
                        : FilterReply.DENY;
            }
        };

        // ------------------------------------------------------------
        // 3. Initialise the processor (it needs a Context, even if mocked)
        // ------------------------------------------------------------
        DefaultProcessor processor = new DefaultProcessor();
        Context mockContext = Mockito.mock(Context.class);
        processor.setContext(mockContext);

        // ------------------------------------------------------------
        // 4. Invoke the protected mainTraverse method (accessible because
        //    the test resides in the same package)
        // ------------------------------------------------------------
        int processedCount = processor.mainTraverse(root, filter);

        // ------------------------------------------------------------
        // 5. Verify the behaviour
        // ------------------------------------------------------------
        // Only the root should be counted as processed because the child
        // is denied by the filter.
        assertEquals("Only the root node should be processed", 1, processedCount);

        // The filter must have been called for both nodes (root first,
        // then child – even though the child is denied, the traversal
        // still visits it to apply the filter).
        assertEquals("Filter should have been invoked for both nodes", 2, visited.size());
        assertSame("First visited node must be root", root, visited.get(0));
        assertSame("Second visited node must be child", child, visited.get(1));
    }
}
