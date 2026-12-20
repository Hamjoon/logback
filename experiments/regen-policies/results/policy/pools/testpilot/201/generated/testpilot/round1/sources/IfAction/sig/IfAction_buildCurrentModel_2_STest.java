package ch.qos.logback.core.joran.conditional;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

// ch.qos.logback.core.joran.conditional.IfAction
// protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name,
//             Attributes attributes)
public class IfAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        IfAction ifAction = new IfAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // ---- Scenario 1: "condition" attribute is present ----
        Mockito.when(attrs.getValue("condition")).thenReturn("someCondition");
        Model model = ifAction.buildCurrentModel(ctx, "if", attrs);
        assertTrue("Returned model should be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be taken from the attribute", "someCondition", ifModel.getCondition());

        // ---- Scenario 2: "condition" attribute is absent ----
        Mockito.when(attrs.getValue("condition")).thenReturn(null);
        Model model2 = ifAction.buildCurrentModel(ctx, "if", attrs);
        assertTrue("Returned model should still be an IfModel", model2 instanceof IfModel);
        IfModel ifModel2 = (IfModel) model2;
        assertNull("Condition should be null when attribute is missing", ifModel2.getCondition());
    }
}
