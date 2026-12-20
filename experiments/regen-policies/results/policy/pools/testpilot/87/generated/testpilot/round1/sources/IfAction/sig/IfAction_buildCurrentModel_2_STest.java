package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class IfAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the SAX Attributes to contain a "condition" attribute
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(1);
        Mockito.when(attrs.getLocalName(0)).thenReturn("condition");
        Mockito.when(attrs.getValue(0)).thenReturn("myCondition");
        Mockito.when(attrs.getValue("condition")).thenReturn("myCondition");

        // Mock the interpretation context – the method does not use it for this test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act: invoke the protected method (package‑private access is allowed here)
        IfAction ifAction = new IfAction();
        Model model = ifAction.buildCurrentModel(ctx, "if", attrs);

        // Assert: the returned model must be an IfModel with the expected condition
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be taken from the attribute", "myCondition", ifModel.getCondition());
    }
}
