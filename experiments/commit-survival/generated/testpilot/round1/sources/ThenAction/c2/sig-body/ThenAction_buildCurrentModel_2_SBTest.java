package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ThenAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and mock collaborators
        ThenAction thenAction = new ThenAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Model result = thenAction.buildCurrentModel(mockContext, "someName", mockAttributes);

        // Assert: a non‑null ThenModel is returned and no interaction with the mocks occurs
        assertNotNull("The returned model should not be null", result);
        assertThat("The returned model should be a ThenModel", result, instanceOf(ThenModel.class));

        // Verify that the method does not touch the supplied arguments
        Mockito.verifyNoInteractions(mockContext, mockAttributes);
    }
}
