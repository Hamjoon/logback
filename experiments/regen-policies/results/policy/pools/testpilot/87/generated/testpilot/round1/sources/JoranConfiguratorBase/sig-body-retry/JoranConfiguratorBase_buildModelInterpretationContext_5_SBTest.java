package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * Tests that {@link JoranConfiguratorBase#buildModelInterpretationContext()}
 * creates the internal appender‑bag map by invoking
 * {@code modelInterpretationContext.createAppenderBags()}.
 */
public class JoranConfiguratorBase_buildModelInterpretationContext_5_SBTest {

    /**
     * Calls the method under test and checks, via reflection, that the
     * {@code SaxEventInterpretationContext} now holds a non‑null {@code Map}
     * that is created by {@code createAppenderBags()}.
     */
    @Test
    public void testBuildModelInterpretContextCreatesAppenderBags() throws Exception {
        // Use a concrete subclass of JoranConfiguratorBase.
        JoranConfiguratorBase configurator = new JoranConfigurator();

        // Invoke the method under test.
        configurator.buildModelInterpretationContext();

        // --------------------------------------------------------------------
        // 1. Obtain the (protected) field 'modelInterpretationContext' from the
        //    configurator instance.
        // --------------------------------------------------------------------
        Field ctxField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
        ctxField.setAccessible(true);
        Object ctxObj = ctxField.get(configurator);
        // The field is expected to be a SaxEventInterpretationContext.
        assertTrue("modelInterpretationContext should be a SaxEventInterpretationContext",
                ctxObj instanceof SaxEventInterpretationContext);
        SaxEventInterpretationContext ctx = (SaxEventInterpretationContext) ctxObj;

        // --------------------------------------------------------------------
        // 2. Inside SaxEventInterpretationContext, Logback stores the appender
        //    bags in a Map (named 'appenderBagMap' in the source).  The exact
        //    name is not part of the public API, so we locate any Map field
        //    that becomes non‑null after the call.
        // --------------------------------------------------------------------
        boolean mapInitialized = false;
        for (Field f : ctx.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(ctx);
                if (value != null) {
                    mapInitialized = true;
                    break;
                }
            }
        }

        assertTrue("createAppenderBags() should have initialized a Map inside the context",
                mapInitialized);
    }
}
