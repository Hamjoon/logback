package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code SiftModelHandler.makeInstance(Context, ModelInterpretationContext)}.
 */
public class SiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Context and a SiftModel populated with test data
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        SiftModel siftModel = new SiftModel();
        siftModel.setDiscriminatorKey("myKey");
        siftModel.setDefaultValue("defaultVal");
        siftModel.setTimeout(123L);
        siftModel.setMaxDepth(5);
        siftModel.setMaxSize(10);
        siftModel.setMaxFiles(2);

        // -----------------------------------------------------------------
        // Arrange – mock a ModelInterpretationContext that returns the above model
        // -----------------------------------------------------------------
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getModel()).thenReturn(siftModel);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mockIC);

        // -----------------------------------------------------------------
        // Assert – the handler is correctly instantiated and configured
        // -----------------------------------------------------------------
        assertNotNull("Handler should not be null", handler);
        assertEquals("Discriminator key should be propagated",
                "myKey", handler.getDiscriminatorKey());
        assertEquals("Default value should be propagated",
                "defaultVal", handler.getDefaultValue());
        assertEquals("Timeout should be propagated",
                123L, handler.getTimeout());
        assertEquals("Max depth should be propagated",
                5, handler.getMaxDepth());
        assertEquals("Max size should be propagated",
                10, handler.getMaxSize());
        assertEquals("Max files should be propagated",
                2, handler.getMaxFiles());
    }
}
