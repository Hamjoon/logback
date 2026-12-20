package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ElseAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and mock dependencies
        ElseAction elseAction = new ElseAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String anyName = "irrelevant";

        // Act: invoke the protected method (accessible because the test is in the same package)
        Model resultModel = elseAction.buildCurrentModel(mockContext, anyName, mockAttributes);

        // Assert: the result must be a non‑null ElseModel instance
        assertNotNull("The model returned by buildCurrentModel should not be null", resultModel);
        assertThat("The model should be an instance of ElseModel", resultModel, instanceOf(ElseModel.class));

        // Verify that the method does not interact with the supplied mocks (it should ignore them)
        Mockito.verifyNoInteractions(mockContext, mockAttributes);
    }
}
