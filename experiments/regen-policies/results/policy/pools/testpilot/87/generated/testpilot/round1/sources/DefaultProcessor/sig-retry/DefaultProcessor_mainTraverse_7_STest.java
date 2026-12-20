package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link DefaultProcessor#mainTraverse(Model, ModelFilter)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link DefaultProcessor} does not have a no‑arg constructor – it requires a {@link Context}
 *       and a {@link ModelInterpretationContext}.</li>
 *   <li{@link Model} does not expose {@code getModelName()} and {@code getChildren()} as public
 *       methods, therefore Mockito could not stub them.</li>
 * </ul>
 *
 * <p>This version creates a tiny concrete {@link Model} implementation that supplies the
 * required methods and supplies the necessary constructor arguments for {@code DefaultProcessor}.
 */
public class DefaultProcessor_mainTraverse_7_STest {

    /**
     * Minimal concrete {@link Model} used only for the purpose of this test.
     */
    private static final class SimpleModel extends Model {
        private final String name;
        private final List<Model> children;

        SimpleModel(String name, List<Model> children) {
            this.name = name;
            this.children = children == null ? Collections.emptyList() : children;
        }

        @Override
        public String getModelName() {
            return name;
        }

        @Override
        public List<Model> getChildren() {
            return children;
        }
    }

    @Test
    public void testMainTraverse() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context and ModelInterpretationContext required by DefaultProcessor
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Create a DefaultProcessor instance with the required constructor arguments
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Build a small model tree:
        // root
        // ├─ childAccept (name = "accept")
        // │   └─ grandChildAccept (name = "accept")
        // └─ childReject (name = "reject")
        SimpleModel grandChildAccept = new SimpleModel("accept", null);
        SimpleModel childAccept = new SimpleModel("accept", Collections.singletonList(grandChildAccept));
        SimpleModel childReject = new SimpleModel("reject", null);
        SimpleModel root = new SimpleModel("root", Arrays.asList(childAccept, childReject));

        // Define a ModelFilter that accepts only models whose name equals "accept"
        ModelFilter acceptOnlyFilter = model -> "accept".equals(model.getModelName());

        // ----- Act -----------------------------------------------------------
        // mainTraverse is protected; invoke it via reflection
        Method mainTraverseMethod = DefaultProcessor.class
                .getDeclaredMethod("mainTraverse", Model.class, ModelFilter.class);
        mainTraverseMethod.setAccessible(true);
        int processedCount = (Integer) mainTraverseMethod.invoke(processor, root, acceptOnlyFilter);

        // ----- Assert ---------------------------------------------------------
        // Expected: childAccept and grandChildAccept are accepted → count = 2
        assertEquals("The number of accepted models should be 2", 2, processedCount);
    }
}
