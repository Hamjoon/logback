package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilder_build_1_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create the builder and inject the required PropertyContainers
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder();

        PropertyContainer localPropContainer = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // The fields are package‑private in the original class; we set them via reflection
        Field localField = PropertyEvalScriptBuilder.class.getDeclaredField("localPropContainer");
        localField.setAccessible(true);
        localField.set(builder, localPropContainer);

        Field contextField = PropertyEvalScriptBuilder.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(builder, context);

        // Act – build a Condition from a trivial script that always returns true
        Condition condition = builder.build("return true;");

        // Assert – the builder should return a non‑null Condition whose evaluate() returns true
        assertNotNull("Condition should not be null", condition);
        assertTrue("Condition.evaluate() should return true", condition.evaluate());
    }
}
