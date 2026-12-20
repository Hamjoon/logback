package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElseAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and mock dependencies
        ElseAction elseAction = new ElseAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: invoke the protected method (accessible because test is in the same package)
        Model model = elseAction.buildCurrentModel(mockContext, "else", mockAttributes);

        // Assert: the returned model must be a non‑null ElseModel instance
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of ElseModel", model, instanceOf(ElseModel.class));

        // Verify that the method does not interact with the supplied context or attributes
        Mockito.verifyZeroInteractions(mockContext, mockAttributes);
    }
}
