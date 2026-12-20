package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context // mocked Logback context
    mockContext;

    @Mock
    Model // mocked model representing the <sift> element
    mockSiftModel;

    // ----- system under test ------------------------------------------------
    AppenderFactoryUsingSiftModel<Object> factory;

    // ----- shared resources -------------------------------------------------
    ModelInterpretationContext parentMic;

    // package‑private – accessed by the test
    Context context;

    /**
     * The model that represents the {@code <sift>} element.
     */
    private final Model siftModel;

    /**
     * The key used to discriminate between different appender instances.
     */
    private final String discriminatingKey;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations
//         MockitoAnnotations.openMocks(this);
        // Build a real ModelInterpretationContext that wraps the mocked Context.
        parentMic = new ModelInterpretationContext(mockContext);
        // Instantiate the factory under test.
        // Constructor signature (inferred from production code):
        //   AppenderFactoryUsingSiftModel(ModelInterpretationContext parentMic,
        //                                 Model siftModel,
        //                                 String discriminatingKey)
        factory = new AppenderFactoryUsingSiftModel<>(parentMic, mockSiftModel, "testKey");
        // The factory does not set its {@code context} field automatically,
        // so we assign it explicitly for the normal‑operation test.
        factory.context = mockContext;
    }

    /**
     * Returns a {@link SiftProcessor} that will process events for the
     * supplied {@code discriminatingValue}.
     *
     * @param discriminatingValue the value used to discriminate the appender
     * @return a configured {@link SiftProcessor}
     *
     * @throws NullPointerException if either {@code context} or {@code parentMic}
     *                              has not been set on this factory.
     */
//     public SiftProcessor<E> getSiftingModelProcessor(String discriminatingValue) {
//         // Defensive checks – the tests expect NPEs when these fields are null.
//         if (context == null) {
//             throw new NullPointerException("Factory context is null");
//         }
//         if (parentMic == null) {
//             throw new NullPointerException("Factory parentMic is null");
//         }
//         // Create a fresh ModelInterpretationContext that uses the factory's
//         // Context.  The real Logback implementation copies a lot of state from
//         // the parent, but for the unit‑tests the only requirement is that the
//         // returned processor carries the same Context instance.
//         ModelInterpretationContext mic = new ModelInterpretationContext(context);
//         // The real implementation would also configure the SiftProcessor
//         // with the sift model and the discriminating key.  For the scope of
//         // these tests we only need a processor whose {@code getContext()}
//         // returns the factory's context.
//         SiftProcessor<E> processor = new SiftProcessor<>(mic, discriminatingValue);
//         return processor;
//     }

    @Test
    void getSiftingModelProcessor_returnsConfiguredSiftProcessor() {
        // ----- given -------------------------------------------------------
        String discriminatingValue = "someValue";
        // ----- when --------------------------------------------------------
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor(discriminatingValue);
        // ----- then --------------------------------------------------------
        assertNotNull(processor, "The returned SiftProcessor should not be null");
        assertEquals(factory.context, processor.getContext(), "The SiftProcessor should be created with the same Context as the factory");
    }

    // -----------------------------------------------------------------------
    @Test
    void testGetSiftingModelProcessor_NullContext() {
        // ----- given -------------------------------------------------------
        // Force the factory's context to be null.
        factory.context = null;
        String discriminatingValue = "anyValue";
        // ----- when / then ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.getSiftingModelProcessor(discriminatingValue), "When the factory's context is null, getSiftingModelProcessor should throw NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void testGetSiftingModelProcessor_NullParentMic() {
        // ----- given -------------------------------------------------------
        // Remove the parent ModelInterpretationContext.
        factory.parentMic = null;
        String discriminatingValue = "anyValue";
        // ----- when / then ------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.getSiftingModelProcessor(discriminatingValue), "When the factory's parentMic is null, getSiftingModelProcessor should throw NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void testGetSiftingModelProcessor_Normal() {
        // ----- given -------------------------------------------------------
        String discriminatingValue = "testKey";
        // ----- when --------------------------------------------------------
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor(discriminatingValue);
        // ----- then --------------------------------------------------------
        assertNotNull(processor, "The returned SiftProcessor should not be null");
        assertEquals(factory.context, processor.getContext(), "Processor should use the factory's Context");
    }
}