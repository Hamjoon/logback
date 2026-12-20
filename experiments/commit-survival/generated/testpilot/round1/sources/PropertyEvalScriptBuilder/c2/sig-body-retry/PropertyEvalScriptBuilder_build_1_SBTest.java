package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link PropertyEvalScriptBuilder#build(String)}.
 *
 * The original test failed because {@link PropertyEvalScriptBuilder} does not have a
 * no‑arg constructor and does not expose a {@code setLocalPropertyContainer(...)} method.
 * The correct usage is to pass the local {@link PropertyContainer} to the constructor
 * and then set the {@link Context} via {@code setContext(...)}.
 */
public class PropertyEvalScriptBuilder_build_1_SBTest {

    @Test
    public void testBuild() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the property containers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        Context ctx = Mockito.mock(Context.class);

        // the script will query the local container for a property named "myKey"
        Mockito.when(local.getProperty("myKey")).thenReturn("myValue");

        // create the builder with the required local property container
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        // inject the context (the real class provides this setter)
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
