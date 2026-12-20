package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doBasicProperty_4_SBTest {

    /**
     * Verifies that {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}
     * correctly delegates to {@code PropertySetter#setProperty} when the aggregation type is
     * {@link AggregationType#AS_BASIC_PROPERTY} and to {@code PropertySetter#addBasicProperty}
     * when the aggregation type is {@link AggregationType#AS_BASIC_PROPERTY_COLLECTION}.
     */
    @Test
    public void testDoBasicProperty() throws Exception {
        // --------------------------------------------------------------------
        // Common test fixtures
        // --------------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getBodyText()).thenReturn("rawBody");
        // the handler calls interpretationContext.subst(model.getBodyText())
        Mockito.when(mic.subst("rawBody")).thenReturn("finalBody");

        PropertySetter parentBean = Mockito.mock(PropertySetter.class);
        String propertyName = "myProperty";

        // --------------------------------------------------------------------
        // 1) aggregation type = AS_BASIC_PROPERTY  -> setProperty should be called
        // --------------------------------------------------------------------
        ImcplicitActionDataForBasicProperty basicData = new ImcplicitActionDataForBasicProperty();
        setField(basicData, "aggregationType", AggregationType.AS_BASIC_PROPERTY);
        setField(basicData, "parentBean", parentBean);
        setField(basicData, "propertyName", propertyName);

        new ImplicitModelHandler().doBasicProperty(mic, model, basicData);

        Mockito.verify(parentBean).setProperty(propertyName, "finalBody");
        Mockito.verify(parentBean, Mockito.never()).addBasicProperty(Mockito.anyString(), Mockito.anyString());

        // --------------------------------------------------------------------
        // 2) aggregation type = AS_BASIC_PROPERTY_COLLECTION -> addBasicProperty should be called
        // --------------------------------------------------------------------
        Mockito.reset(parentBean); // clear previous interactions

        ImcplicitActionDataForBasicProperty collData = new ImcplicitActionDataForBasicProperty();
        setField(collData, "aggregationType", AggregationType.AS_BASIC_PROPERTY_COLLECTION);
        setField(collData, "parentBean", parentBean);
        setField(collData, "propertyName", propertyName);

        new ImplicitModelHandler().doBasicProperty(mic, model, collData);

        Mockito.verify(parentBean).addBasicProperty(propertyName, "finalBody");
        Mockito.verify(parentBean, Mockito.never()).setProperty(Mockito.anyString(), Mockito.anyString());
    }

    /**
     * Utility that sets a (possibly non‑public) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
