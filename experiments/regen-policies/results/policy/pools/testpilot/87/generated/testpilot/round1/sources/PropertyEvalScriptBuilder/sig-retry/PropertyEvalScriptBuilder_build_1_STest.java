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
        // Arrange: create a mock PropertyContainer and the builder that needs it.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(mockContainer);
        String script = "true"; // Groovy script – the last expression is the return value.

        // Act: build the Condition from the script.
        Condition condition = builder.build(script);

        // Assert: the condition is not null and evaluates to true.
        assertNotNull("Condition should not be null", condition);
        boolean evaluationResult = condition.evaluate(); // evaluate takes no arguments
        assertTrue("Condition should evaluate to true", evaluationResult);
    }
}
