package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.spi.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doComplex_5_STest {

    @Test
    public void testDoComplex() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the handler and all collaborators
        // -----------------------------------------------------------------
        // mock the Context and BeanDescriptionCache required by the constructor
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache beanCache = Mockito.mock(BeanDescriptionCache.class);

        // the constructor of ImplicitModelHandler expects (Context, BeanDescriptionCache)
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanCache);

        // a real ComponentModel instance – we will inspect its state after the call
        ComponentModel componentModel = new ComponentModel();

        // create a real data holder and populate its fields via reflection
        ImplicitModelDataForComplexProperty data = new ImplicitModelDataForComplexProperty();

        final String expectedClassName = "java.lang.String";
        final String expectedPropertyName = "myComplexProp";

        // pick any aggregation type that exists in the enum (avoid referencing a
        // possibly missing constant name)
        AggregationType expectedAgg = AggregationType.values()[0];

        // set the private fields of the data object
        Field compClassField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("componentClassName");
        compClassField.setAccessible(true);
        compClassField.set(data, expectedClassName);

        Field propNameField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("propertyName");
        propNameField.setAccessible(true);
        propNameField.set(data, expectedPropertyName);

        Field aggField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        aggField.set(data, expectedAgg);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        // the first argument (ModelInterpretationContext) is not used by the
        // current implementation of doComplex, so we can safely pass null.
        handler.doComplex(null, componentModel, data);

        // -----------------------------------------------------------------
        // Assert – retrieve the ImplicitModel that the handler added to the
        //          component model and verify its state
        // -----------------------------------------------------------------
        // ComponentModel keeps its implicit models in a private List field.
        // Access it via reflection.
        Field implicitModelsField = ComponentModel.class
                .getDeclaredField("implicitModels");
        implicitModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ImplicitModel> implicitModels = (List<ImplicitModel>) implicitModelsField
                .get(componentModel);

        assertNotNull("ComponentModel should contain an implicit model list", implicitModels);
        assertEquals("Exactly one implicit model should have been added", 1, implicitModels.size());

        ImplicitModel capturedModel = implicitModels.get(0);
        assertNotNull("ImplicitModel should have been created", capturedModel);

        // Use reflection to read the (private) fields that the handler populates.
        Field classNameField = ImplicitModel.class.getDeclaredField("componentClassName");
        classNameField.setAccessible(true);
        String actualClassName = (String) classNameField.get(capturedModel);
        assertEquals("Component class name must be copied", expectedClassName, actualClassName);

        Field propertyNameField = ImplicitModel.class.getDeclaredField("propertyName");
        propertyNameField.setAccessible(true);
        String actualPropertyName = (String) propertyNameField.get(capturedModel);
        assertEquals("Property name must be copied", expectedPropertyName, actualPropertyName);

        Field aggTypeField = ImplicitModel.class.getDeclaredField("aggregationType");
        aggTypeField.setAccessible(true);
        AggregationType actualAgg = (AggregationType) aggTypeField.get(capturedModel);
        assertEquals("Aggregation type must be copied", expectedAgg, actualAgg);
    }
}
