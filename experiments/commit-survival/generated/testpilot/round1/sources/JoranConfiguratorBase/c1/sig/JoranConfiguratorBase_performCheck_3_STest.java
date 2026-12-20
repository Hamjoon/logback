package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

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

    @Test
    public void testPerformCheck() {
        // ----- arrange -------------------------------------------------------
        // mock a sanity checker
        SanityChecker checker = mock(SanityChecker.class);

        // mock a child model (leaf)
        Model child = mock(Model.class);
        when(child.getChildren()).thenReturn(Collections.emptyList());

        // mock a root model that has the child
        Model root = mock(Model.class);
        when(root.getChildren()).thenReturn(Collections.singletonList(child));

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
