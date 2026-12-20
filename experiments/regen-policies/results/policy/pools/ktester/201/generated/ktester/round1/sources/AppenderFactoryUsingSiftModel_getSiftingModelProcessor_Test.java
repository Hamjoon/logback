package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.joran.spi.JoranException;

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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations
        MockitoAnnotations.openMocks(this);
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
