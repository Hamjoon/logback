package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class AppenderRefAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // ----- scenario 1: valid "ref" attribute -----
        Attributes attrsWithRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithRef.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myAppender");

        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        Model model = action.buildCurrentModel(ctx, "appender-ref", attrsWithRef);

        assertNotNull("Model should not be null when ref attribute is present", model);
        assertTrue("Model should be an instance of AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        assertEquals("myAppender", appenderRefModel.getRef());

        // ----- scenario 2: missing "ref" attribute -----
        Attributes attrsWithoutRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutRef.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);

        Model missingRefModel = action.buildCurrentModel(ctx, "appender-ref", attrsWithoutRef);
        assertNotNull("Model should still be created even when ref attribute is missing", missingRefModel);
        assertTrue("Model should be an instance of AppenderRefModel", missingRefModel instanceof AppenderRefModel);
        AppenderRefModel missingRefAppenderModel = (AppenderRefModel) missingRefModel;
        assertNull("Ref property should be null when the ref attribute is missing", missingRefAppenderModel.getRef());
    }
}
