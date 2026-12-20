package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doBasicProperty_4_SBTest {

    /**
     * Verifies that {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImplicitActionDataForBasicProperty)}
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
        ImplicitActionDataForBasicProperty basicData =
                new ImplicitActionDataForBasicProperty(parentBean,
                                                       AggregationType.AS_BASIC_PROPERTY,
                                                       propertyName);

        // ImplicitModelHandler needs a Context and a BeanDescriptionCache – both can be mocked
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        handler.doBasicProperty(mic, model, basicData);

        Mockito.verify(parentBean).setProperty(propertyName, "finalBody");
        Mockito.verify(parentBean, Mockito.never())
               .addBasicProperty(Mockito.anyString(), Mockito.anyString());

        // --------------------------------------------------------------------
        // 2) aggregation type = AS_BASIC_PROPERTY_COLLECTION -> addBasicProperty should be called
        // --------------------------------------------------------------------
        Mockito.reset(parentBean); // clear previous interactions

        ImplicitActionDataForBasicProperty collData =
                new ImplicitActionDataForBasicProperty(parentBean,
                                                       AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                                                       propertyName);

        handler.doBasicProperty(mic, model, collData);

        Mockito.verify(parentBean).addBasicProperty(propertyName, "finalBody");
        Mockito.verify(parentBean, Mockito.never())
               .setProperty(Mockito.anyString(), Mockito.anyString());
    }
}
