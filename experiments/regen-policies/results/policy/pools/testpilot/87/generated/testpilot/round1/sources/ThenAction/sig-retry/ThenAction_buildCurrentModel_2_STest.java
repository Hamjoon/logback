package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ThenAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ThenAction thenAction = new ThenAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        String expectedName = "myThen";
        // Attributes are not used by the current implementation, but we provide a mock for completeness
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: invoke the protected method (accessible because the test class is in the same package)
        Model model = thenAction.buildCurrentModel(mockContext, expectedName, mockAttributes);

        // Assert: the returned model must be a ThenModel with the correct name
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ThenModel", model instanceof ThenModel);
        ThenModel thenModel = (ThenModel) model;
        assertEquals("Model name should be set to the supplied name", expectedName, thenModel.getName());
    }
}
