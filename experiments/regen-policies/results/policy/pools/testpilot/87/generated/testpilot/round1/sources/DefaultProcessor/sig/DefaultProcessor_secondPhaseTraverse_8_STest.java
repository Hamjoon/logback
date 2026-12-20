package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Unit test for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 * The test builds a tiny model tree (root → child) and uses a {@link ModelFilter}
 * mock that accepts only the root node. The expected traversal count is therefore
 * {@code 1}.
 */
public class DefaultProcessor_secondPhaseTraverse_8_STest {

    @Test
    public void testSecondPhaseTraverse() {
        // ----- arrange -------------------------------------------------------
        // Mock the root model
        Model root = Mockito.mock(Model.class);
        // Mock a child model
        Model child = Mockito.mock(Model.class);

        // root has one child; child has no children
        List<Model> rootChildren = Collections.singletonList(child);
        Mockito.when(root.getChildren()).thenReturn(rootChildren);
        Mockito.when(child.getChildren()).thenReturn(Collections.emptyList());

        // Mock a ModelFilter that accepts only the root model
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.accept(root)).thenReturn(true);
        Mockito.when(filter.accept(child)).thenReturn(false);

        // Instance of the class under test
        DefaultProcessor processor = new DefaultProcessor();

        // ----- act -----------------------------------------------------------
        int traversedCount = processor.secondPhaseTraverse(root, filter);

        // ----- assert --------------------------------------------------------
        // Only the root should be counted because the filter rejects the child
        assertEquals("The traversal should count only the accepted root model", 1, traversedCount);
    }
}
