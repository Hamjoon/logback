package ch.qos.logback.core.model;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelUtil_setProperty_2_SDTest {

    @Test
    public void testSetProperty() {
        // ------------------------------------------------------------
        // Arrange – create a real Context and a ModelInterpretationContext
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        // ModelInterpretationContext has a constructor that accepts a Context.
        // The concrete class internally creates an InterpretationContext.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // ------------------------------------------------------------
        // Act – set a LOCAL scoped property
        // ------------------------------------------------------------
        String localKey = "local.test";
        String localValue = "localValue";
        ModelUtil.setProperty(mic, localKey, localValue, Scope.LOCAL);

        // ------------------------------------------------------------
        // Assert – the property must be present only in the InterpretationContext
        // ------------------------------------------------------------
        InterpretationContext ic = mic.getInterpretationContext();
        assertEquals("LOCAL scoped property should be stored in the InterpretationContext",
                localValue, ic.getProperty(localKey));
        assertNull("LOCAL scoped property must NOT be stored in the Context",
                context.getProperty(localKey));

        // ------------------------------------------------------------
        // Act – set a GLOBAL scoped property
        // ------------------------------------------------------------
        String globalKey = "global.test";
        String globalValue = "globalValue";
        ModelUtil.setProperty(mic, globalKey, globalValue, Scope.GLOBAL);

        // ------------------------------------------------------------
        // Assert – the property must be present in the Context (and also visible via the IC)
        // ------------------------------------------------------------
        assertEquals("GLOBAL scoped property should be stored in the Context",
                globalValue, context.getProperty(globalKey));
        // The InterpretationContext delegates to the Context for GLOBAL properties,
        // so it should also be retrievable from the IC.
        assertEquals("GLOBAL scoped property should be visible through the InterpretationContext",
                globalValue, ic.getProperty(globalKey));
    }
}
