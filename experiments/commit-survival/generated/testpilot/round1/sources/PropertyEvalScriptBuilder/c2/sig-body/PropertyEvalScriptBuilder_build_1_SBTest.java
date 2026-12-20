package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PropertyEvalScriptBuilder_build_1_SBTest {

    @Test
    public void testBuild() throws Exception {
        // ----- arrange -------------------------------------------------------
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder();

        // mock the property containers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        Context ctx = Mockito.mock(Context.class);

        // the script will query the local container for a property named "myKey"
        Mockito.when(local.getProperty("myKey")).thenReturn("myValue");

        // inject the containers into the builder (the real class provides these setters)
        builder.setLocalPropertyContainer(local);
        builder.setContext(ctx);

        // a tiny script that uses the helper method supplied by PropertyWrapperForScripts
        String script = "return getProperty(\"myKey\").equals(\"myValue\");";

        // ----- act -----------------------------------------------------------
        Condition condition = builder.build(script);

        // ----- assert --------------------------------------------------------
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("The script should evaluate to true", condition.evaluate());
    }
}
