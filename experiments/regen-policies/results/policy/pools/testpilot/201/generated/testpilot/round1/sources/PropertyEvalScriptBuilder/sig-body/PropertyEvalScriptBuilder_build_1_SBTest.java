package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link PropertyEvalScriptBuilder#build(String)} method.
 * The test builds a simple script that returns {@code true} and verifies that the
 * resulting {@link Condition} evaluates to {@code true}.
 */
public class PropertyEvalScriptBuilder_build_1_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create the builder and mock the required property containers
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder();
        PropertyContainer localPropContainer = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // The builder expects two fields: localPropContainer and context.
        // They are set via reflection to avoid depending on package‑private setters.
        java.lang.reflect.Field localField = PropertyEvalScriptBuilder.class
                .getDeclaredField("localPropContainer");
        localField.setAccessible(true);
        localField.set(builder, localPropContainer);

        java.lang.reflect.Field contextField = PropertyEvalScriptBuilder.class
                .getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(builder, context);

        // Act – build a Condition from a trivial script that returns true
        Condition condition = builder.build("return true;");

        // Assert – the generated Condition must evaluate to true
        // The Condition interface defines a boolean evaluate() method.
        java.lang.reflect.Method evaluateMethod = condition.getClass()
                .getMethod("evaluate");
        Object result = evaluateMethod.invoke(condition);
        assertTrue("The script should evaluate to true", (Boolean) result);
    }
}
