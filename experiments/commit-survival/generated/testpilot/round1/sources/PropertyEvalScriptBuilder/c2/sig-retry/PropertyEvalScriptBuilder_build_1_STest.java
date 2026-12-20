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
        // Arrange: create a mock PropertyContainer and the builder that needs it
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(mockContainer);
        String script = "return true;";

        // Act: build the Condition from the script
        Condition condition = builder.build(script);

        // Assert: the condition should evaluate to true (no arguments required)
        assertTrue("The condition built from \"return true;\" should evaluate to true",
                condition.evaluate());
    }
}
