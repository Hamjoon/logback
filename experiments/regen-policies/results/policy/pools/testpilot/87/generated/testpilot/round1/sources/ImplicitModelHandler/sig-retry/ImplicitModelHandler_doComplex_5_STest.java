package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ImplicitModelHandler#doComplex(ModelInterpretationContext, ComponentModel, ImplicitModelDataForComplexProperty)}.
 */
public class ImplicitModelHandler_doComplex_5_STest {

    @Test
    public void testDoComplex() {
        // ------------------------------------------------------------
        // Arrange – create the collaborators that the handler will use.
        // ------------------------------------------------------------
        // Mock the interpretation context – only pushModel is used.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock the parent component model – we only need to verify that a child
        // component model is added to it.
        ComponentModel parent = Mockito.mock(ComponentModel.class);

        // Mock a simple Model that will act as the implicit model returned by the
        // data object.
        Model implicitModel = Mockito.mock(Model.class);

        // Create a real data object (the class provides a constructor that
        // accepts the implicit model and the name that should be used for the
        // child component).  If the constructor signature changes in a future
        // version, adjust the arguments accordingly.
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(implicitModel, "child");

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        // ImplicitModelHandler needs a Context and a BeanDescriptionCache.
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        handler.doComplex(mic, parent, data);

        // ------------------------------------------------------------
        // Assert – verify the expected interactions.
        // ------------------------------------------------------------
        // 1. Verify that the parent received a child component model.
        ArgumentCaptor<ComponentModel> childCaptor = ArgumentCaptor.forClass(ComponentModel.class);
        Mockito.verify(parent, Mockito.times(1)).addChild(childCaptor.capture());
        ComponentModel child = childCaptor.getValue();

        // The child must carry the implicit model supplied by the data object.
        assertSame("The child component should contain the implicit model",
                implicitModel, child.getModel());

        // The child's name must be the one supplied by the data object.
        assertEquals("The child component should have the name supplied by the data",
                "child", child.getName());

        // 2. Verify that the interpretation context pushed the newly created child.
        Mockito.verify(mic, Mockito.times(1)).pushModel(child);
    }
}
