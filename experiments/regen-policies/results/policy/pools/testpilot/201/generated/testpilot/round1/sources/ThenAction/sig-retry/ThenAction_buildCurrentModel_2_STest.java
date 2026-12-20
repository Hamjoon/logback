package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ThenAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange
        ThenAction thenAction = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "myThen";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar"); // sample attribute

        // Act – invoke the protected method via reflection
        Method buildCurrentModel = ThenAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        buildCurrentModel.setAccessible(true);
        Object modelObj = buildCurrentModel.invoke(thenAction, ctx, elementName, attrs);

        // Assert that the returned object is a ThenModel
        assertTrue("Returned object should be a ThenModel", modelObj instanceof ThenModel);
        ThenModel thenModel = (ThenModel) modelObj;

        // ---- Verify the model name (stored in the private 'name' field) ----
        Field nameField = ThenModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(thenModel);
        assertEquals("Model name should match the supplied element name", elementName, actualName);

        // ---- Verify that the attribute was transferred to the model ----
        // The attribute map is a private field (named 'attributeMap') in the superclass Model.
        Field attrMapField = thenModel.getClass().getSuperclass().getDeclaredField("attributeMap");
        attrMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> attrMap = (Map<String, String>) attrMapField.get(thenModel);
        assertNotNull("Attribute map should not be null", attrMap);
        assertEquals("Attribute value should be transferred to the model", "bar", attrMap.get("foo"));
    }
}
