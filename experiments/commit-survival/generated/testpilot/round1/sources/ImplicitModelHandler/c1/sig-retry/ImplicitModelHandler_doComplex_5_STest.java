package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.InterpretationContext;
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
        // Mock the interpretation context that the handler will push the new
        // component model onto.
        InterpretationContext mic = Mockito.mock(InterpretationContext.class);

        // Mock the parent component model – the handler will add a child to it.
        ComponentModel parent = Mockito.mock(ComponentModel.class);

        // The implicit model that represents the complex property.
        ImplicitModel implicitModel = new ImplicitModel();

        // Build a real ImplicitModelDataForComplexProperty instance – the
        // handler reads the property name, model name and the implicit model
        // from this object.
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty("myProp", "myModel", implicitModel);

        // Mock the dependencies required by the ImplicitModelHandler constructor.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache beanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanDescriptionCache);
        handler.doComplex(mic, parent, actionData);

        // ------------------------------------------------------------
        // Assert – verify the expected interactions and state
        // ------------------------------------------------------------

        // The handler must push the newly created component model onto the
        // interpretation context's model stack.
        ArgumentCaptor<ComponentModel> childCaptor = ArgumentCaptor.forClass(ComponentModel.class);
        Mockito.verify(mic).pushModel(childCaptor.capture());
        ComponentModel createdChild = childCaptor.getValue();

        // The newly created child must carry the model name supplied by the
        // action data.
        assertEquals("myModel", createdChild.getModelName());

        // The handler must also add the child to the supplied parent component
        // model.  Since the addChild method may not be public in the version of
        // Logback used for the test, we verify the interaction via Mockito.
        Mockito.verify(parent).addChild(Mockito.eq(createdChild));
    }
}
