package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThenAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange
        ThenAction thenAction = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "myThen";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar"); // add a sample attribute

        // Act – invoke the protected method via reflection
        Method buildCurrentModel = ThenAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        buildCurrentModel.setAccessible(true);
        Object modelObj = buildCurrentModel.invoke(thenAction, ctx, elementName, attrs);

        // Assert
        assertTrue("Returned object should be a ThenModel", modelObj instanceof ThenModel);
        ThenModel thenModel = (ThenModel) modelObj;

        // The name supplied to the method should be stored in the model
        assertEquals("Model name should match the supplied element name", elementName, thenModel.getName());

        // The attribute added to the Attributes instance should be transferred to the model
        assertEquals("Attribute value should be transferred to the model", "bar", thenModel.getAttribute("foo"));
    }
}
