package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilder_build_1_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – mock the property containers
        PropertyContainer localPropContainer = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // The script will query property "foo" and compare it to "bar"
        Mockito.when(localPropContainer.getProperty("foo")).thenReturn("bar");
        // context is not used in this simple script, but we provide a mock anyway
        Mockito.when(context.getProperty(Mockito.anyString())).thenReturn(null);

        // Create the builder using the constructor that accepts the local property container
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(localPropContainer);

        // Inject the mocked context via reflection (the field is private)
        Field contextField = PropertyEvalScriptBuilder.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(builder, context);

        // Act – build a Condition from a simple script
        String script = "return property(\"foo\").equals(\"bar\");";
        Condition condition = builder.build(script);

        // Assert – the condition should be non‑null and evaluate to true
        assertNotNull("Condition instance should not be null", condition);
        assertTrue("Condition should evaluate to true for matching property", condition.evaluate());

        // Verify that the property lookup was performed on the local container
        Mockito.verify(localPropContainer).getProperty("foo");
    }
}
