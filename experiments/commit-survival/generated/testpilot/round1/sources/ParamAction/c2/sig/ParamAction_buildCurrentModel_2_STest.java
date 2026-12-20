package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ParamAction_buildCurrentModel_2_STest {

    /**
     * Verifies that {@link ParamAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates a {@link ParamModel} populated with the expected {@code name}, {@code value}
     * and optional {@code scope} attributes.
     */
    @Test
    public void testBuildCurrentModel() {
        // ---------- first scenario: name, value and scope are present ----------
        Attributes attrsWithScope = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithScope.getValue(CoreConstants.NAME_ATTR)).thenReturn("myParam");
        Mockito.when(attrsWithScope.getValue(CoreConstants.VALUE_ATTR)).thenReturn("myValue");
        Mockito.when(attrsWithScope.getValue(CoreConstants.SCOPE_ATTR)).thenReturn("myScope");

        // expose the protected method via an anonymous subclass
        ParamAction action = new ParamAction() {
            Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes atts) {
                return super.buildCurrentModel(ctx, name, atts);
            }
        };

        Model modelWithScope = ((ParamAction) action).exposeBuildCurrentModel(
                Mockito.mock(SaxEventInterpretationContext.class), null, attrsWithScope);

        assertTrue("Returned model should be a ParamModel", modelWithScope instanceof ParamModel);
        ParamModel paramModelWithScope = (ParamModel) modelWithScope;
        assertEquals("myParam", paramModelWithScope.getName());
        assertEquals("myValue", paramModelWithScope.getValue());
        assertEquals("myScope", paramModelWithScope.getScope());

        // ---------- second scenario: name and value present, scope absent ----------
        Attributes attrsWithoutScope = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutScope.getValue(CoreConstants.NAME_ATTR)).thenReturn("anotherParam");
        Mockito.when(attrsWithoutScope.getValue(CoreConstants.VALUE_ATTR)).thenReturn("anotherValue");
        Mockito.when(attrsWithoutScope.getValue(CoreConstants.SCOPE_ATTR)).thenReturn(null);

        Model modelWithoutScope = ((ParamAction) action).exposeBuildCurrentModel(
                Mockito.mock(SaxEventInterpretationContext.class), null, attrsWithoutScope);

        assertTrue("Returned model should be a ParamModel", modelWithoutScope instanceof ParamModel);
        ParamModel paramModelWithoutScope = (ParamModel) modelWithoutScope;
        assertEquals("anotherParam", paramModelWithoutScope.getName());
        assertEquals("anotherValue", paramModelWithoutScope.getValue());
        assertNull("Scope should be null when not supplied", paramModelWithoutScope.getScope());
    }
}
