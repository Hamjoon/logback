package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class AppenderRefAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Mock the Attributes to return a specific ref value
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myAppender");

        // Mock the interpretation context (no behavior needed for this test)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Create the action under test
        AppenderRefAction action = new AppenderRefAction();

        // First invocation – attribute present
        Model model = action.buildCurrentModel(ctx, "someName", attrs);
        assertTrue("Returned model should be an AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("myAppender", arm.getRef());

        // Second invocation – attribute missing (null)
        Mockito.when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        Model modelNull = action.buildCurrentModel(ctx, "someName", attrs);
        assertTrue("Returned model should still be an AppenderRefModel", modelNull instanceof AppenderRefModel);
        AppenderRefModel armNull = (AppenderRefModel) modelNull;
        assertNull("Ref should be null when the attribute is missing", armNull.getRef());
    }
}
