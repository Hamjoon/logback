package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilder_build_1_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – create the builder with the required constructor argument
        PropertyContainer context = Mockito.mock(PropertyContainer.class);
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(context);

        // Mock the local property container that the builder expects to use
        PropertyContainer localPropContainer = Mockito.mock(PropertyContainer.class);

        // The fields are package‑private in the original class; we set them via reflection
        Field localField = PropertyEvalScriptBuilder.class.getDeclaredField("localPropContainer");
        localField.setAccessible(true);
        localField.set(builder, localPropContainer);

        // Act – build a Condition from a trivial script that always returns true
        Condition condition = builder.build("return true;");

        // Assert – the builder should return a non‑null Condition whose evaluate() returns true
        assertNotNull("Condition should not be null", condition);
        assertTrue("Condition.evaluate() should return true", condition.evaluate());
    }
}
