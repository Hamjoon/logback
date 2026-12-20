package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class ThenAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create mocks for the parameters required by the protected method
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "then";

        // Act: invoke the protected method (accessible because the test resides in the same package)
        ThenAction thenAction = new ThenAction();
        Model resultModel = thenAction.buildCurrentModel(mockContext, elementName, mockAttributes);

        // Assert: the method should return a non‑null ThenModel instance
        assertNotNull("The returned model should not be null", resultModel);
        assertTrue("The returned model should be an instance of ThenModel",
                resultModel instanceof ThenModel);
    }
}
