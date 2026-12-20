package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class AppenderAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method accessible for testing.
     */
    private static class TestableAppenderAction extends AppenderAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // ----- scenario 1: both attributes present -----
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(AppenderAction.CLASS_ATTRIBUTE)).thenReturn("com.example.MyAppender");
        Mockito.when(attrs.getValue(AppenderAction.NAME_ATTRIBUTE)).thenReturn("myAppender");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        TestableAppenderAction action = new TestableAppenderAction();

        Model model = action.invokeBuildCurrentModel(ctx, null, attrs);
        assertTrue("Returned model should be an AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;
        assertEquals("com.example.MyAppender", appenderModel.getClassName());
        assertEquals("myAppender", appenderModel.getName());

        // ----- scenario 2: attributes missing (null values) -----
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue(AppenderAction.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrsMissing.getValue(AppenderAction.NAME_ATTRIBUTE)).thenReturn(null);

        Model modelMissing = action.invokeBuildCurrentModel(ctx, null, attrsMissing);
        assertTrue("Returned model should still be an AppenderModel even when attributes are missing",
                modelMissing instanceof AppenderModel);
        AppenderModel appenderModelMissing = (AppenderModel) modelMissing;
        assertNull("Class name should be null when attribute is missing", appenderModelMissing.getClassName());
        assertNull("Appender name should be null when attribute is missing", appenderModelMissing.getName());
    }
}
