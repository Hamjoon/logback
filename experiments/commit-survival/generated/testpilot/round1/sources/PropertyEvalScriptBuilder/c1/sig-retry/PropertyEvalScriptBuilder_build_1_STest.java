package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyEvalScriptBuilder#build(String)}.
 */
public class PropertyEvalScriptBuilder_build_1_STest {

    @Test
    public void testBuild() throws Exception {
        // Arrange: create a mocked PropertyContainer and a mocked Context.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(mockContainer);
        Context mockContext = Mockito.mock(Context.class);
        builder.setContext(mockContext);

        // Act: build a condition from a trivial script that always returns true.
        Condition condition = builder.build("return true;");

        // Assert: the condition is non‑null and evaluates to true.
        assertNotNull("The built Condition should not be null", condition);
        assertTrue("The Condition should evaluate to true", condition.evaluate());
    }
}
