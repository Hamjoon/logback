package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImplicitModelHandler_doComplex_5_STest {

    @Test
    public void testDoComplex() {
        // ------------------------------------------------------------
        // Arrange – create the collaborators required by doComplex()
        // ------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ComponentModel parent = Mockito.mock(ComponentModel.class);
        ImplicitModelDataForComplexProperty actionData = Mockito.mock(ImplicitModelDataForComplexProperty.class);

        // The action data supplies the property name and the model name that the
        // handler must use when it creates the new ComponentModel.
        Mockito.when(actionData.getPropertyName()).thenReturn("myProp");
        Mockito.when(actionData.getModelName()).thenReturn("myModel");

        // The implicit model that represents the complex property.  A real
        // instance is sufficient – the handler only reads its class name.
        ImplicitModel implicitModel = new ImplicitModel();
        Mockito.when(actionData.getImplicitModel()).thenReturn(implicitModel);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();
        handler.doComplex(mic, parent, actionData);

        // ------------------------------------------------------------
        // Assert – verify the expected interactions and state
        // ------------------------------------------------------------

        // The handler must create a new ComponentModel and add it as a child
        // of the supplied parent component model.
        ArgumentCaptor<ComponentModel> childCaptor = ArgumentCaptor.forClass(ComponentModel.class);
        Mockito.verify(parent).addChild(childCaptor.capture());
        ComponentModel createdChild = childCaptor.getValue();

        // The newly created child must carry the model name supplied by the
        // action data.
        assertEquals("myModel", createdChild.getModelName());

        // The handler must push the newly created component model onto the
        // interpretation context's model stack so that subsequent parsing
        // events are applied to it.
        Mockito.verify(mic).pushModel(createdChild);
    }
}
