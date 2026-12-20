package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the required collaborators
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The attribute name used by IfAction for the condition is "condition"
        final String CONDITION_ATTR = "condition";
        final String EXPECTED_CONDITION = "someCondition";

        Mockito.when(mockAttributes.getValue(CONDITION_ATTR)).thenReturn(EXPECTED_CONDITION);

        // Act: invoke the protected method (accessible because the test class is in the same package)
        IfAction ifAction = new IfAction();
        Model model = ifAction.buildCurrentModel(mockContext, "if", mockAttributes);

        // Assert: the returned model must be an IfModel with the expected condition set
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be set from the attribute", EXPECTED_CONDITION, ifModel.getCondition());
    }
}
