package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The static factory method returns a non‑null handler.</li>
 *   <li>The returned handler is an instance of {@link SequenceNumberGeneratorModelHandler}.</li>
 *   <li>The handler stores the {@link SequenceNumberGeneratorModel} supplied by the {@link ModelInterpretationContext}.</li>
 * </ul>
 *
 * The test uses Mockito to mock the {@link Context} and {@link ModelInterpretationContext}
 * because the real implementations are not required for this unit‑level verification.
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Create a concrete model instance that the handler is expected to keep.
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // (Optionally set model attributes here if the implementation reads them.
        //  For this test we only need the instance itself.)

        // Configure the mock ModelInterpretationContext to return our model.
        Mockito.when(mockMic.getModel()).thenReturn(model);

        // Act: invoke the static factory method.
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic contract checks.
        assertNotNull("makeInstance should never return null", handler);
        assertTrue("Handler should be an instance of SequenceNumberGeneratorModelHandler",
                handler instanceof SequenceNumberGeneratorModelHandler);

        // Assert: the handler must retain the model supplied by the ModelInterpretationContext.
        // The 'model' field is declared in the superclass ModelHandlerBase, so we access it via reflection.
        try {
            // The field is declared in ModelHandlerBase (the direct superclass of the concrete handler).
            java.lang.reflect.Field modelField = ModelHandlerBase.class.getDeclaredField("model");
            modelField.setAccessible(true);
            Object storedModel = modelField.get(handler);
            assertSame("The handler must store the exact model instance provided by the context",
                    model, storedModel);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify stored model via reflection: " + e.getMessage());
        }
    }
}
