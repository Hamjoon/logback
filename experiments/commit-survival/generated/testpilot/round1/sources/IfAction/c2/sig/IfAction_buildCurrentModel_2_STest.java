package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class IfAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the SAX Attributes to return a specific condition value
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("condition")).thenReturn("myCondition");

        // The interpretation context is not used by the current implementation,
        // but we provide a mock to satisfy the method signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act – invoke the protected method (accessible because the test class is in the same package)
        IfAction action = new IfAction();
        Model model = action.buildCurrentModel(ctx, "if", attrs);

        // Assert – the returned model must be an IfModel with the expected condition
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be copied from the Attributes", "myCondition", ifModel.getCondition());

        // Additional check: when the attribute is absent, the condition should be null
        Mockito.when(attrs.getValue("condition")).thenReturn(null);
        Model modelNoCond = action.buildCurrentModel(ctx, "if", attrs);
        assertTrue(modelNoCond instanceof IfModel);
        assertNull(((IfModel) modelNoCond).getCondition());
    }
}
