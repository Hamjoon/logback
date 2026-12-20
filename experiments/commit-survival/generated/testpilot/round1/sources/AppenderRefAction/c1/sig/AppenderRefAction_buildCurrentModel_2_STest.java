package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the Attributes to return a valid "ref" value
        Attributes attributes = Mockito.mock(Attributes.class);
        String expectedRef = "myAppender";
        Mockito.when(attributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(expectedRef);

        // Mock the interpretation context (not used by the method under test)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Create the action instance
        AppenderRefAction action = new AppenderRefAction();

        // Act: invoke the protected method (accessible because the test is in the same package)
        Model model = action.buildCurrentModel(ctx, "someName", attributes);

        // Assert: the returned model is an AppenderRefModel with the expected ref attribute
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertEquals("Ref attribute should be set correctly", expectedRef, appenderRefModel.getRef());
    }
}
