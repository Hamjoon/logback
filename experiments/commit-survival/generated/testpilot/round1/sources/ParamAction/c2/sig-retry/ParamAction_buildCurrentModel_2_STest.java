package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ParamAction_buildCurrentModel_2_STest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method visible for testing.
     */
    private static class TestableParamAction extends ParamAction {
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String elementName,
                                             Attributes atts) {
            return super.buildCurrentModel(ctx, elementName, atts);
        }
    }

    /**
     * Verifies that {@link ParamAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates a {@link ParamModel} populated with the expected {@code name}, {@code value}
     * and optional {@code scope} attributes.
     */
    @Test
    public void testBuildCurrentModel() {
        // ---------- first scenario: name, value and scope are present ----------
        Attributes attrsWithScope = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithScope.getValue("name")).thenReturn("myParam");
        Mockito.when(attrsWithScope.getValue("value")).thenReturn("myValue");
        Mockito.when(attrsWithScope.getValue("scope")).thenReturn("myScope");

        TestableParamAction action = new TestableParamAction();

        Model modelWithScope = action.exposeBuildCurrentModel(
                Mockito.mock(SaxEventInterpretationContext.class), null, attrsWithScope);

        assertTrue("Returned model should be a ParamModel", modelWithScope instanceof ParamModel);
        ParamModel paramModelWithScope = (ParamModel) modelWithScope;
        assertEquals("myParam", paramModelWithScope.getName());
        assertEquals("myValue", paramModelWithScope.getValue());
        assertEquals("myScope", paramModelWithScope.getScope());

        // ---------- second scenario: name and value present, scope absent ----------
        Attributes attrsWithoutScope = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutScope.getValue("name")).thenReturn("anotherParam");
        Mockito.when(attrsWithoutScope.getValue("value")).thenReturn("anotherValue");
        Mockito.when(attrsWithoutScope.getValue("scope")).thenReturn(null);

        Model modelWithoutScope = action.exposeBuildCurrentModel(
                Mockito.mock(SaxEventInterpretationContext.class), null, attrsWithoutScope);

        assertTrue("Returned model should be a ParamModel", modelWithoutScope instanceof ParamModel);
        ParamModel paramModelWithoutScope = (ParamModel) modelWithoutScope;
        assertEquals("anotherParam", paramModelWithoutScope.getName());
        assertEquals("anotherValue", paramModelWithoutScope.getValue());
        assertNull("Scope should be null when not supplied", paramModelWithoutScope.getScope());
    }
}
