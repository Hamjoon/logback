package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // ----- arrange -----
        // mock the Attributes object to return a name and a value
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn("myName");
        Mockito.when(attrs.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn("myValue");

        // mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        ParamAction action = new ParamAction();

        // ----- act -----
        Model model = action.buildCurrentModel(ctx, "ignoredElementName", attrs);

        // ----- assert -----
        assertThat(model, instanceOf(ParamModel.class));
        ParamModel paramModel = (ParamModel) model;
        assertEquals("myName", paramModel.getName());
        assertEquals("myValue", paramModel.getValue());

        // ----- additional scenario: missing attributes -----
        // reset the mock to return null for both attributes
        Mockito.reset(attrs);
        Mockito.when(attrs.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrs.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn(null);

        Model modelMissing = action.buildCurrentModel(ctx, "ignoredElementName", attrs);
        assertThat(modelMissing, instanceOf(ParamModel.class));
        ParamModel paramMissing = (ParamModel) modelMissing;
        assertNull(paramMissing.getName());
        assertNull(paramMissing.getValue());
    }
}
