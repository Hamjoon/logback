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
        // Arrange: create the action and mock collaborators
        ElseAction elseAction = new ElseAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "else";

        // Act: invoke the protected method (accessible because test is in the same package)
        Model result = elseAction.buildCurrentModel(mockContext, elementName, mockAttributes);

        // Assert: the result must be a non‑null ElseModel instance
        assertNotNull("buildCurrentModel should not return null", result);
        assertThat("Returned model should be an ElseModel", result, instanceOf(ElseModel.class));

        // Verify that the method does not interact with the supplied mocks
        Mockito.verifyNoInteractions(mockContext, mockAttributes);
    }
}
