package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the SAX Attributes to return a specific condition value
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue("condition")).thenReturn("myCondition");

        // Mock the interpretation context (its behavior is not needed for this test)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act: invoke the protected method (accessible because the test class is in the same package)
        IfAction ifAction = new IfAction();
        Model model = ifAction.buildCurrentModel(ctx, "if", attributes);

        // Assert: the returned model must be an IfModel with the expected condition
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be copied from the Attributes", "myCondition", ifModel.getCondition());
    }
}
