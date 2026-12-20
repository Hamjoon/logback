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
        // Arrange: create the builder and a trivial script that always returns true
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder();
        String script = "return true;";

        // Act: build the Condition from the script
        Condition condition = builder.build(script);

        // Assert: the condition should evaluate to true for any PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        assertTrue("The condition built from \"return true;\" should evaluate to true",
                condition.evaluate(mockContainer));
    }
}
