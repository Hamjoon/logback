package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit test for {@link ModelInterpretationContext#getDependeeNamesForModel(Model)}.
 *
 * The test creates a mock {@link Model} that pretends to have a single
 * dependency expressed via a "ref" attribute. The {@link ModelInterpretationContext}
 * instance is exercised and the returned list of dependency names is verified.
 */
public class ModelInterpretationContext_getDependeeNamesForModel_24_STest {

    @Test
    public void testGetDependeeNamesForModel() {
        // --------------------------------------------------------------------
        // Arrange – create a mock Model that reports a "ref" attribute.
        // --------------------------------------------------------------------
        Model mockModel = Mockito.mock(Model.class);

        // The attribute map that the real implementation inspects.
        Map<String, String> attributes = new HashMap<>();
        attributes.put("ref", "myAppender");          // typical dependency attribute
        attributes.put("someOther", "value");        // unrelated attribute – should be ignored

        // Stub the Model to return the attribute map.
        // In the current Logback version the method is called getAttributes().
        Mockito.when(mockModel.getAttributes()).thenReturn(attributes);

        // --------------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext with a simple Context.
        // --------------------------------------------------------------------
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        List<String> dependeeNames = mic.getDependeeNamesForModel(mockModel);

        // --------------------------------------------------------------------
        // Assert – the list should contain exactly the name from the "ref" attribute.
        // --------------------------------------------------------------------
        assertNotNull("Returned list must not be null", dependeeNames);
        assertThat("Dependee list should contain the expected name",
                dependeeNames, Matchers.contains("myAppender"));
        assertEquals("Dependee list should contain exactly one element",
                1, dependeeNames.size());

        // Verify that the mock was queried as expected (helps catch accidental
        // changes in the implementation that would require additional stubbing).
        Mockito.verify(mockModel).getAttributes();
    }
}
