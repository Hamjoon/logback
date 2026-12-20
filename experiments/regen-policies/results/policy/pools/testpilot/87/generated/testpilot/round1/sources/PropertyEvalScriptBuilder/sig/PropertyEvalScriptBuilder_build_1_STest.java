package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyEvalScriptBuilder#build(String)}.
 */
public class PropertyEvalScriptBuilder_build_1_STest {

    @Test
    public void testBuild() throws Exception {
        // Arrange: create the builder and a simple script that always evaluates to true.
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder();
        String script = "true"; // Groovy script – the last expression is the return value.

        // Act: build the Condition from the script.
        Condition condition = builder.build(script);

        // Assert: the condition is not null and evaluates to true for any PropertyContainer.
        assertNotNull("Condition should not be null", condition);
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        boolean evaluationResult = condition.evaluate(mockContainer);
        assertTrue("Condition should evaluate to true", evaluationResult);
    }
}
