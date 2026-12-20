package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests the recursive behaviour of {@link Model#deepMarkAsSkipped()}.
 * The test creates a root model with two child models, stubs the
 * {@code getSubModels()} calls and verifies that {@code markAsSkipped()}
 * is invoked on the root and on each child exactly once.
 */
public class Model_deepMarkAsSkipped_5_SBTest {

    @Test
    public void testDeepMarkAsSkipped() {
        // Create a real‑method spy for the root model
        Model root = Mockito.mock(Model.class, Mockito.CALLS_REAL_METHODS);
        // Create two child models, also using real‑method behaviour
        Model child1 = Mockito.mock(Model.class, Mockito.CALLS_REAL_METHODS);
        Model child2 = Mockito.mock(Model.class, Mockito.CALLS_REAL_METHODS);

        // Stub the hierarchy: root has two children, children have none
        List<Model> rootChildren = Arrays.asList(child1, child2);
        Mockito.when(root.getSubModels()).thenReturn(rootChildren);
        Mockito.when(child1.getSubModels()).thenReturn(Collections.emptyList());
        Mockito.when(child2.getSubModels()).thenReturn(Collections.emptyList());

        // Invoke the method under test
        root.deepMarkAsSkipped();

        // Verify that markAsSkipped() was called on every model exactly once
        Mockito.verify(root, Mockito.times(1)).markAsSkipped();
        Mockito.verify(child1, Mockito.times(1)).markAsSkipped();
        Mockito.verify(child2, Mockito.times(1)).markAsSkipped();

        // Additionally, ensure that deepMarkAsSkipped() was propagated to children
        Mockito.verify(child1, Mockito.times(1)).deepMarkAsSkipped();
        Mockito.verify(child2, Mockito.times(1)).deepMarkAsSkipped();
    }
}
