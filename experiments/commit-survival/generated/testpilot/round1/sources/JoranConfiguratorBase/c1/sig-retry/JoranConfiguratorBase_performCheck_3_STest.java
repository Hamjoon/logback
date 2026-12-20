package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Tests for {@link JoranConfiguratorBase#performCheck(SanityChecker, Model)}.
 */
public class JoranConfiguratorBase_performCheck_3_STest {

    /**
     * Subclass that exposes the protected {@code performCheck} method for testing.
     */
    private static class TestableJoranConfigurator extends JoranConfiguratorBase {
        void callPerformCheck(SanityChecker sc, Model model) {
            // invoke the protected method from the superclass
            super.performCheck(sc, model);
        }
    }

    /**
     * Minimal concrete {@link Model} implementation that allows us to set the
     * children list directly.  Only the methods required by {@code performCheck}
     * are overridden.
     */
    private static class SimpleModel extends Model {
        private final List<Model> children;

        SimpleModel() {
            this.children = Collections.emptyList();
        }

        SimpleModel(List<Model> children) {
            this.children = children;
        }

        @Override
        public List<Model> getChildren() {
            return children;
        }
    }

    @Test
    public void testPerformCheck() {
        // ----- arrange -------------------------------------------------------
        // mock a sanity checker
        SanityChecker checker = mock(SanityChecker.class);

        // create a child model (leaf)
        Model child = new SimpleModel();

        // create a root model that has the child
        Model root = new SimpleModel(Collections.singletonList(child));

        // ----- act -----------------------------------------------------------
        new TestableJoranConfigurator().callPerformCheck(checker, root);

        // ----- assert --------------------------------------------------------
        // the checker should be invoked once for the root and once for the child
        verify(checker, times(2)).check(any(Model.class));

        // verify the order: root first, then child
        InOrder inOrder = inOrder(checker);
        inOrder.verify(checker).check(root);
        inOrder.verify(checker).check(child);
    }
}
