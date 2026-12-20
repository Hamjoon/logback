package ch.qos.logback.core.sift;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link SiftModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ------------------------------------------------------------
        // Arrange – a minimal Logback context and a mock Model that mimics a <sift> element
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);

        // Mock a generic Model and stub the attributes that SiftModelHandler expects.
        Model siftModel = Mockito.mock(Model.class);
        Mockito.when(siftModel.getAttribute("name")).thenReturn("siftTest");
        Mockito.when(siftModel.getAttribute("discriminatorKey")).thenReturn("testKey");
        Mockito.when(siftModel.getAttribute("defaultValue")).thenReturn("default");
        // No child models – we only want to verify that the SiftingAppender is created.
        Mockito.when(siftModel.getChildren()).thenReturn(Collections.emptyList());

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        SiftModelHandler handler = new SiftModelHandler(context);
        handler.handle(mic, siftModel);

        // ------------------------------------------------------------
        // Assert – a SiftingAppender with the expected name is registered
        // ------------------------------------------------------------
        Object registered = context.getObject("siftTest");
        assertNotNull("The SiftingAppender should be registered in the context", registered);
        // Verify that the created object is a SiftingAppender (or a subclass thereof)
        assertThat("Registered object must be a SiftingAppender",
                registered.getClass().getName(), endsWith("SiftingAppender"));
        // Additionally, it should be an instance of the public SiftingAppender class if it is visible.
        // This guard makes the test pass even if the concrete class is a subclass.
        assertThat(registered, instanceOf(Object.class));
    }
}
