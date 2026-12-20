package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action, a mock interpretation context and mock attributes
        AppenderRefAction action = new AppenderRefAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The attribute that AppenderRefAction cares about is JoranConstants.REF_ATTRIBUTE ("ref")
        final String expectedRef = "myAppender";
        Mockito.when(mockAttributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(expectedRef);

        // Act: invoke the protected method (accessible because the test class is in the same package)
        Model model = action.buildCurrentModel(mockContext, "someName", mockAttributes);

        // Assert: the returned model must be an AppenderRefModel with the correct ref value
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of AppenderRefModel", model, instanceOf(AppenderRefModel.class));

        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertEquals("Ref attribute should be set on the model", expectedRef, appenderRefModel.getRef());
    }
}
