package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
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

/**
 * Tests for {@link ImplicitModelHandler#doComplex(ModelInterpretationContext, ComponentModel, ImplicitModelDataForComplexProperty)}.
 */
public class ImplicitModelHandler_doComplex_5_STest {

    @Test
    public void testDoComplex() {
        // ------------------------------------------------------------
        // Arrange – create the collaborators that the handler will use.
        // ------------------------------------------------------------
        // The interpretation context is only used for its pushModel method,
        // therefore a mock is sufficient.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // The parent component model – we only need to verify that a child
        // component model is added to it, so a mock works as well.
        ComponentModel parent = Mockito.mock(ComponentModel.class);

        // The data object supplied by the implicit action.  It must return an
        // ImplicitModel that represents the nested element and the name that
        // should be used for the new child component.
        ImplicitModelDataForComplexProperty data = Mockito.mock(ImplicitModelDataForComplexProperty.class);
        ImplicitModel implicitModel = new ImplicitModel();
        implicitModel.setName("childModel");               // name of the nested model
        Mockito.when(data.getImplicitModel()).thenReturn(implicitModel);
        Mockito.when(data.getInAppendedName()).thenReturn("child"); // name for the child component

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();
        handler.doComplex(mic, parent, data);

        // ------------------------------------------------------------
        // Assert – verify the expected interactions.
        // ------------------------------------------------------------
        // 1. The parent component model must receive a new child component model.
        Mockito.verify(parent, Mockito.times(1))
               .addChild(Mockito.argThat(child -> {
                   // The child should carry the name supplied by the action data.
                   // We cannot rely on a concrete implementation, but we can
                   // check that the child’s model is the same instance we passed.
                   return child != null && child.getModel() == implicitModel;
               }));

        // 2. The interpretation context must push the newly created child model.
        Mockito.verify(mic, Mockito.times(1))
               .pushModel(Mockito.argThat(pushed -> pushed != null && pushed.getModel() == implicitModel));
    }
}
