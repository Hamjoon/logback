package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ImplicitModelHandler#doBasicProperty(ModelInterpretationContext, Model, ImcplicitActionDataForBasicProperty)}.
 */
public class ImplicitModelHandler_doBasicProperty_4_SBTest {

    @Test
    public void testDoBasicProperty() throws Exception {
        // ----- common test data -------------------------------------------------
        // Mocked ModelInterpretationContext – only the subst method is used.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.subst(Mockito.anyString())).thenReturn("substitutedValue");

        // Mocked Model – only getBodyText is used.
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getBodyText()).thenReturn("rawBody");

        // Mocked PropertySetter – we verify the two possible calls.
        PropertySetter parentBean = Mockito.mock(PropertySetter.class);

        // ----- first scenario: AS_BASIC_PROPERTY -------------------------------
        ImcplicitActionDataForBasicProperty basicData = new ImcplicitActionDataForBasicProperty();

        // The fields in ImcplicitActionDataForBasicProperty are package‑private in Logback,
        // therefore we set them via reflection to keep the test independent of the actual
        // visibility modifiers.
        Field aggField = ImcplicitActionDataForBasicProperty.class.getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        aggField.set(basicData, AggregationType.AS_BASIC_PROPERTY);

        Field parentField = ImcplicitActionDataForBasicProperty.class.getDeclaredField("parentBean");
        parentField.setAccessible(true);
        parentField.set(basicData, parentBean);

        Field nameField = ImcplicitActionDataForBasicProperty.class.getDeclaredField("propertyName");
        nameField.setAccessible(true);
        nameField.set(basicData, "myProp");

        // Execute the method under test.
        new ImplicitModelHandler().doBasicProperty(mic, model, basicData);

        // Verify that setProperty was called with the substituted value.
        Mockito.verify(parentBean, Mockito.times(1))
                .setProperty("myProp", "substitutedValue");
        Mockito.verify(parentBean, Mockito.never())
                .addBasicProperty(Mockito.anyString(), Mockito.anyString());

        // ----- second scenario: AS_BASIC_PROPERTY_COLLECTION ------------------
        // Reset the mock to clear previous interactions.
        Mockito.reset(parentBean);

        ImcplicitActionDataForBasicProperty collData = new ImcplicitActionDataForBasicProperty();

        aggField.set(collData, AggregationType.AS_BASIC_PROPERTY_COLLECTION);
        parentField.set(collData, parentBean);
        nameField.set(collData, "myProp");

        // Execute the method again with the collection aggregation type.
        new ImplicitModelHandler().doBasicProperty(mic, model, collData);

        // Verify that addBasicProperty was called with the substituted value.
        Mockito.verify(parentBean, Mockito.times(1))
                .addBasicProperty("myProp", "substitutedValue");
        Mockito.verify(parentBean, Mockito.never())
                .setProperty(Mockito.anyString(), Mockito.anyString());
    }
}
