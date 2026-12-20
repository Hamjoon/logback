package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ImplicitModelData;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit test for {@link ImplicitModelHandler#handle(ModelInterpretationContext, Model)}.
 *
 * The test verifies that when an {@link ImplicitModel} containing a {@link ComponentModel}
 * is supplied, the handler creates an {@link ImplicitModelData} instance and registers it
 * with the {@link ModelInterpretationContext}.  The verification is performed on a real
 * {@link ModelInterpretationContextImpl} instance rather than a mock, because the
 * {@code addImplicitModelData} method is not part of the public {@code ModelInterpretationContext}
 * interface.
 */
public class ImplicitModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // -----------------------------------------------------------------
        // Arrange – create a minimal ComponentModel.  We use a mock because
        // the handler only needs to store the reference; no real behaviour
        // of ComponentModel is required for this test.
        // -----------------------------------------------------------------
        ComponentModel componentModel = Mockito.mock(ComponentModel.class);

        // -----------------------------------------------------------------
        // Arrange – create an ImplicitModel that returns the mocked
        // ComponentModel via its getter.
        // -----------------------------------------------------------------
        ImplicitModel implicitModel = Mockito.mock(ImplicitModel.class);
        Mockito.when(implicitModel.getComponentModel()).thenReturn(componentModel);

        // -----------------------------------------------------------------
        // Arrange – create the infrastructure required by ImplicitModelHandler:
        // a Context, a BeanDescriptionCache and a concrete ModelInterpretationContext.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        BeanDescriptionCache beanCache = new BeanDescriptionCache();
        ModelInterpretationContext mic = new ModelInterpretationContextImpl(context, beanCache);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanCache);
        handler.handle(mic, implicitModel);

        // -----------------------------------------------------------------
        // Assert – the context must contain exactly one ImplicitModelData whose
        // component model is the one we supplied.
        // -----------------------------------------------------------------
        List<ImplicitModelData> dataList = mic.getImplicitModelDataList();
        assertNotNull("Implicit model data list should not be null", dataList);
        assertEquals("Exactly one ImplicitModelData should have been added", 1, dataList.size());

        ImplicitModelData capturedData = dataList.get(0);
        assertNotNull("ImplicitModelData should not be null", capturedData);
        assertSame("ComponentModel stored in ImplicitModelData must be the one we supplied",
                componentModel, capturedData.getComponentModel());
    }
}
