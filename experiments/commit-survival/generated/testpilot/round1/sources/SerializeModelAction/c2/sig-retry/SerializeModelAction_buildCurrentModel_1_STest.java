package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SerializeModelAction_buildCurrentModel_1_STest {

    /**
     * Verifies that {@link SerializeModelAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates a {@link SerializeModelModel} and correctly copies the "file" and "asXML"
     * attributes from the supplied {@link Attributes} instance.
     */
    @Test
    public void testBuildCurrentModel() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – first scenario: both attributes present
        // --------------------------------------------------------------------
        Attributes attrsAll = Mockito.mock(Attributes.class);
        Mockito.when(attrsAll.getValue("file")).thenReturn("target/model.xml");
        Mockito.when(attrsAll.getValue("asXML")).thenReturn("true");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        Model modelAll = action.callBuildCurrentModel(ctx, "serialize", attrsAll);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        assertThat(modelAll, instanceOf(SerializeModelModel.class));
        SerializeModelModel smAll = (SerializeModelModel) modelAll;
        assertEquals("target/model.xml", smAll.getFile());
        assertTrue(smAll.getAsXML());

        // --------------------------------------------------------------------
        // Arrange – second scenario: only the mandatory attribute present
        // --------------------------------------------------------------------
        Attributes attrsPartial = Mockito.mock(Attributes.class);
        Mockito.when(attrsPartial.getValue("file")).thenReturn("target/partial.model");
        Mockito.when(attrsPartial.getValue("asXML")).thenReturn(null); // attribute missing

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        Model modelPartial = action.callBuildCurrentModel(ctx, "serialize", attrsPartial);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        assertThat(modelPartial, instanceOf(SerializeModelModel.class));
        SerializeModelModel smPartial = (SerializeModelModel) modelPartial;
        assertEquals("target/partial.model", smPartial.getFile());
        // default for asXML is false when the attribute is absent or not "true"
        assertFalse(smPartial.getAsXML());
    }

    /**
     * Helper subclass that exposes the protected {@code buildCurrentModel} method
     * for testing purposes.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }
}
