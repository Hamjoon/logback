package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Unit test for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 * The test builds a tiny model tree (root → child) and uses a {@link ModelFilter}
 * implementation that accepts only the root node. The expected traversal count
 * is therefore {@code 1}.
 */
public class DefaultProcessor_secondPhaseTraverse_8_STest {

    /**
     * Minimal concrete {@link Model} implementation that allows us to build a
     * simple tree structure required for the test.
     */
    private static class SimpleModel implements Model {

        private final List<Model> children = new ArrayList<>();

        @Override
        public List<Model> getChildren() {
            return children;
        }

        @Override
        public void addChild(Model child) {
            children.add(child);
        }

        // -----------------------------------------------------------------
        // The remaining methods of the {@link Model} interface are not needed
        // for this particular test, so we provide trivial implementations.
        // -----------------------------------------------------------------
        @Override
        public Class<? extends Model> getModelClass() {
            return this.getClass();
        }

        @Override
        public Model getParent() {
            return null;
        }

        @Override
        public void setParent(Model parent) {
            // no‑op
        }

        @Override
        public String getInclusionPattern() {
            return null;
        }

        @Override
        public void setInclusionPattern(String pattern) {
            // no‑op
        }
    }

    @Test
    public void testSecondPhaseTraverse() {
        // ----- arrange -------------------------------------------------------
        // Build a tiny model tree: root → child
        SimpleModel root = new SimpleModel();
        SimpleModel child = new SimpleModel();
        root.addChild(child);               // root has one child
        // child has no children (already the case)

        // ModelFilter that accepts only the root model
        ModelFilter filter = model -> model == root;

        // Mock the required constructor arguments for DefaultProcessor
        Context context = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // Instance of the class under test
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // ----- act -----------------------------------------------------------
        int traversedCount = processor.secondPhaseTraverse(root, filter);

        // ----- assert --------------------------------------------------------
        // Only the root should be counted because the filter rejects the child
        assertEquals("The traversal should count only the accepted root model", 1, traversedCount);
    }
}
