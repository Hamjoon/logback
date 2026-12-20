package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class ShutdownHookAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Instance under test
        ShutdownHookAction action = new ShutdownHookAction();

        // -----------------------------------------------------------------
        // Mock a SaxEventInterpretationContext with deep stubs so we can
        // stub the chained call getModelInterpretationContext().getModel()
        // without needing the concrete ModelInterpretationContext class.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext iec = Mockito.mock(
                SaxEventInterpretationContext.class,
                Mockito.RETURNS_DEEP_STUBS);

        // -----------------------------------------------------------------
        // 1️⃣  Correct model (ShutdownHookModel) and no name → should be true
        // -----------------------------------------------------------------
        Mockito.when(iec.getModelInterpretationContext().getModel())
               .thenReturn(new ShutdownHookModel());

        Attributes attrsNoExtra = Mockito.mock(Attributes.class);
        Mockito.when(attrsNoExtra.getLength()).thenReturn(0); // no attributes at all

        boolean okWhenCorrect = action.validPreconditions(iec, null, attrsNoExtra);
        assertTrue("validPreconditions should return true for a proper ShutdownHookModel and a null name",
                okWhenCorrect);

        // -----------------------------------------------------------------
        // 2️⃣  Correct model but a name attribute is supplied → should be false
        // -----------------------------------------------------------------
        boolean notOkWithName = action.validPreconditions(iec, "illegalName", attrsNoExtra);
        assertFalse("validPreconditions should return false when a name attribute is provided",
                notOkWithName);

        // -----------------------------------------------------------------
        // 3️⃣  Correct model but unexpected XML attributes are present → should be false
        // -----------------------------------------------------------------
        Attributes attrsWithExtra = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithExtra.getLength()).thenReturn(1); // simulate an unexpected attribute

        boolean notOkWithAttrs = action.validPreconditions(iec, null, attrsWithExtra);
        assertFalse("validPreconditions should return false when unexpected XML attributes are present",
                notOkWithAttrs);

        // -----------------------------------------------------------------
        // 4️⃣  Wrong model type (generic Model) → should be false
        // -----------------------------------------------------------------
        Model genericModel = Mockito.mock(Model.class);
        Mockito.when(iec.getModelInterpretationContext().getModel()).thenReturn(genericModel);
        // reuse a clean attribute mock (no extra attributes)
        Mockito.when(attrsNoExtra.getLength()).thenReturn(0);

        boolean notOkWrongModel = action.validPreconditions(iec, null, attrsNoExtra);
        assertFalse("validPreconditions should return false when the surrounding model is not a ShutdownHookModel",
                notOkWrongModel);
    }
}
