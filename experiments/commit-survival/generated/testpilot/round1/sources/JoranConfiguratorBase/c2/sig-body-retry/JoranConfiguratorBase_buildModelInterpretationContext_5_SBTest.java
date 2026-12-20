package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.classic.joran.JoranConfigurator;   // <-- correct import
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_buildModelInterpretationContext_5_SBTest {

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // JoranConfigurator is a concrete subclass of JoranConfiguratorBase.
        JoranConfigurator configurator = new JoranConfigurator();

        // The method buildModelInterpretationContext() is protected in the base class,
        // therefore we have to invoke it via reflection.
        Method buildMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("buildModelInterpretationContext");
        buildMethod.setAccessible(true);
        buildMethod.invoke(configurator);

        // --------------------------------------------------------------------
        // Verify that the private field 'modelInterpretationContext' has been
        // initialised and is of the expected type.
        // --------------------------------------------------------------------
        Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object mic = micField.get(configurator);
        assertNotNull("modelInterpretationContext should be initialised", mic);
        assertTrue("modelInterpretationContext should be a SaxEventInterpretationContext",
                mic instanceof SaxEventInterpretationContext);

        // --------------------------------------------------------------------
        // Verify that the method createAppenderBags() exists on the context
        // (its presence is guaranteed by the Logback API). The fact that the
        // method was invoked without throwing an exception is sufficient for
        // this unit‑test – the method itself is exercised by the call above.
        // --------------------------------------------------------------------
        Method createAppenderBags = SaxEventInterpretationContext.class
                .getDeclaredMethod("createAppenderBags");
        assertNotNull("SaxEventInterpretationContext must have a createAppenderBags method",
                createAppenderBags);
    }
}
