package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyEvalScriptBuilder#build(String)}.
 */
public class PropertyEvalScriptBuilder_build_1_STest {

    @Test
    public void testBuild() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock a PropertyContainer that returns the expected value
        // -----------------------------------------------------------------
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("foo")).thenReturn("bar");

        // -----------------------------------------------------------------
        // Create the builder, give it the mocked PropertyContainer and a dummy
        // context
        // -----------------------------------------------------------------
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new ContextBase());

        // The script we want to compile: a simple property equality test
        String script = "foo == 'bar'";

        // -----------------------------------------------------------------
        // Act – build the Condition from the script
        // -----------------------------------------------------------------
        Condition condition = builder.build(script);

        // -----------------------------------------------------------------
        // Assert – the condition must be non‑null
        // -----------------------------------------------------------------
        assertNotNull("Condition should not be null", condition);

        // -----------------------------------------------------------------
        // The Condition needs the same PropertyContainer that the script
        // will query.  Most Condition implementations expose a setter for it.
        // -----------------------------------------------------------------
        condition.setPropertyContainer(pc);

        // -----------------------------------------------------------------
        // Act – evaluate the condition
        // -----------------------------------------------------------------
        boolean evaluationResult = condition.evaluate();

        // -----------------------------------------------------------------
        // Assert – the condition should evaluate to true because the property
        // matches the script
        // -----------------------------------------------------------------
        assertTrue("Condition should evaluate to true when the property matches the script",
                evaluationResult);
    }
}
