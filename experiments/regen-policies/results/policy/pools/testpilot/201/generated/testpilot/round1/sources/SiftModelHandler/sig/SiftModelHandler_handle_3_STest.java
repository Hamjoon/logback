package ch.qos.logback.core.sift;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link SiftModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ------------------------------------------------------------
        // Arrange – a minimal Logback context and a mock SiftModel
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);

        // Mock a SiftModel that supplies the mandatory attributes.
        SiftModel siftModel = Mockito.mock(SiftModel.class);
        Mockito.when(siftModel.getName()).thenReturn("siftTest");
        Mockito.when(siftModel.getDiscriminatorKey()).thenReturn("testKey");
        Mockito.when(siftModel.getDefaultValue()).thenReturn("default");
        // No child models – we only want to verify that the SiftingAppender is created.
        Mockito.when(siftModel.getChildren()).thenReturn(Collections.emptyList());

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        SiftModelHandler handler = new SiftModelHandler();
        handler.handle(mic, siftModel);

        // ------------------------------------------------------------
        // Assert – a SiftingAppender with the expected name is registered
        // ------------------------------------------------------------
        Object registered = context.getObject("siftTest");
        assertNotNull("The SiftingAppender should be registered in the context", registered);
        assertThat("Registered object must be a SiftingAppender",
                registered, instanceOf(ch.qos.logback.core.sift.SiftingAppender.class));
    }
}
