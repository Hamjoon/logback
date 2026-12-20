package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doComplex_5_STest {

    @Test
    public void testDoComplex() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the handler and all collaborators (mostly mocks)
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();

        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ComponentModel componentModel = Mockito.mock(ComponentModel.class);
        ImplicitModelDataForComplexProperty data = Mockito.mock(ImplicitModelDataForComplexProperty.class);

        // configure the data mock – these are the values the handler must copy
        final String expectedClassName = "java.lang.String";
        final String expectedPropertyName = "myComplexProp";
        final AggregationType expectedAgg = AggregationType.AS_ELEMENT;

        Mockito.when(data.getComponentClassName()).thenReturn(expectedClassName);
        Mockito.when(data.getPropertyName()).thenReturn(expectedPropertyName);
        Mockito.when(data.getAggregationType()).thenReturn(expectedAgg);
        // the handler may also query the context for a PropertySetter – we return a dummy one
        PropertySetter dummySetter = new PropertySetter(new Object());
        Mockito.when(mic.getPropertySetter()).thenReturn(dummySetter);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        handler.doComplex(mic, componentModel, data);

        // -----------------------------------------------------------------
        // Assert – capture the ImplicitModel that the handler added to the
        //          component model and verify its state
        // -----------------------------------------------------------------
        ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
        Mockito.verify(componentModel).addImplicitModel(captor.capture());

        ImplicitModel capturedModel = captor.getValue();
        assertNotNull("ImplicitModel should have been created", capturedModel);

        // Use reflection to read the (private) fields that the handler populates.
        // This avoids a direct dependency on the getters which may not exist.
        Field classNameField = ImplicitModel.class.getDeclaredField("componentClassName");
        classNameField.setAccessible(true);
        String actualClassName = (String) classNameField.get(capturedModel);
        assertEquals("Component class name must be copied", expectedClassName, actualClassName);

        Field propertyNameField = ImplicitModel.class.getDeclaredField("propertyName");
        propertyNameField.setAccessible(true);
        String actualPropertyName = (String) propertyNameField.get(capturedModel);
        assertEquals("Property name must be copied", expectedPropertyName, actualPropertyName);

        Field aggField = ImplicitModel.class.getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        AggregationType actualAgg = (AggregationType) aggField.get(capturedModel);
        assertEquals("Aggregation type must be copied", expectedAgg, actualAgg);
    }
}
