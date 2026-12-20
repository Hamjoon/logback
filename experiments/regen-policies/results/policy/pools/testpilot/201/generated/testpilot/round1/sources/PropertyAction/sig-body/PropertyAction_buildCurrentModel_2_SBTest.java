package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class PropertyAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the interpretation context (not used by the method) and the Attributes
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Define expected attribute values
        String expectedName = "myTestName";
        String expectedValue = "myTestValue";
        String expectedFile = "/tmp/test.properties";
        String expectedResource = "classpath:test.properties";
        String expectedScope = "context";

        // Stub the attribute look‑ups using the constants defined in PropertyAction
        Mockito.when(mockAttributes.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn(expectedName);
        Mockito.when(mockAttributes.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn(expectedValue);
        Mockito.when(mockAttributes.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn(expectedFile);
        Mockito.when(mockAttributes.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn(expectedResource);
        Mockito.when(mockAttributes.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn(expectedScope);

        // Act: invoke the protected method (accessible because the test is in the same package)
        PropertyAction action = new PropertyAction();
        Model model = action.buildCurrentModel(mockContext, "ignoredElementName", mockAttributes);

        // Assert: the returned model must be a PropertyModel with the expected field values
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);
        PropertyModel propertyModel = (PropertyModel) model;

        assertThat(propertyModel.getName(), Matchers.equalTo(expectedName));
        assertThat(propertyModel.getValue(), Matchers.equalTo(expectedValue));
        assertThat(propertyModel.getFile(), Matchers.equalTo(expectedFile));
        assertThat(propertyModel.getResource(), Matchers.equalTo(expectedResource));
        assertThat(propertyModel.getScopeStr(), Matchers.equalTo(expectedScope));
    }
}
