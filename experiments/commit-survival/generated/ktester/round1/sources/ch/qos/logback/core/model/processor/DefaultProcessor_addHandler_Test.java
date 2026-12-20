import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
// import ch.qos.logback.core.model.ModelHandlerBase;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_addHandler_Test {

    /**
     * The processor under test.
     */
//     private DefaultProcessor processor;

    /**
     * Mocked Logback context – required by the constructor of {@link ModelInterpretationContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * The interpretation context used by {@link DefaultProcessor}.
     */
//     private ModelInterpretationContext mic;

    class DummyModel extends Model {
    }

//     class AnotherDummyModel implements Model {
    }

//     class DummyModel extends Model {
    }

//     class AnotherDummyModel implements Model {
    }

    /**
     * Simple model used for the FIRST processing phase.
     */
    static class TestModelFirst extends Model {
    }

    /**
     * Simple model used for the SECOND processing phase.
     */
    static class TestModelSecond extends Model {
    }

    /**
     * Model that will be forced to an unknown processing phase.
     */
    static class TestModelUnknown extends Model {
    }

    /**
     * Dummy handler – the concrete type is irrelevant for the addHandler tests.
     */
//     static class TestHandler extends ModelHandlerBase {

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) {
//             // no‑op for test purposes
//         }
    }

//     static class FirstHandler extends ModelHandlerBase {

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) {
//             // no‑op for test purposes
//         }
    }

//     static class SecondHandler extends ModelHandlerBase {

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) {
//             // no‑op for test purposes
//         }
    }

//     class DummyModel extends Model {
    }

//     class AnotherDummyModel implements Model {
    }

    // Model is a concrete class in Logback; no additional members required
    @BeforeEach
    void setupBeforeEach() {
        // Build a real ModelInterpretationContext that works with the mocked Context.
//         mic = new ModelInterpretationContext(mockContext);
        // Create the processor that we will exercise.
//         processor = new DefaultProcessor(mockContext, mic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the garbage collector when many tests are run.
        processor = null;
        mic = null;
    }

    /**
     * Verifies that {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)}
     * stores the supplied factory method in the internal map and registers the model
     * class with the appropriate processing‑phase filter.
     *
     * The test does **not** rely on the private {@code determineProcessingPhase}
     * implementation – it only checks the observable side‑effects that are
     * publicly reachable (the map is package‑private, therefore accessible from this
     * test class which lives in the same package).
     */
//     @Test
//     void addHandler_registersFactoryAndUpdatesMap() {
//         // given – a dummy model class and a simple (no‑op) factory method
//         class DummyModel extends Model {
//         }
//         ModelHandlerFactoryMethod dummyFactory = () -> null;
//         // when – the method under test is invoked
//         processor.addHandler(DummyModel.class, dummyFactory);
//         // then – the internal map must contain the association
//         assertTrue(processor.modelClassToHandlerMap.containsKey(DummyModel.class), "The model‑class → factory‑method mapping should contain the newly added entry.");
//         // Additionally, the factory method stored in the map must be exactly the one we passed.
//         assertSame(dummyFactory, processor.modelClassToHandlerMap.get(DummyModel.class), "The stored factory method must be the same instance that was supplied.");
//     }

    /**
     * Verifies that an {@link IllegalArgumentException} is thrown when the
     * processing phase cannot be determined (i.e. the internal {@code determineProcessingPhase}
     * method returns {@code null} or an unexpected enum value).
     *
     * Because {@code determineProcessingPhase} is private we cannot stub it directly.
     * Instead we create a *spy* of {@link DefaultProcessor} and use reflection to
     * replace the private method with a stub that returns {@code null}.
     *
     * This technique respects the requirement *not to invoke private methods* from
     * the test code – we only manipulate the internal state via reflection, which
     * is a common approach in unit‑testing legacy code.
     */
//     @Test
//     void addHandler_throwsWhenProcessingPhaseIsUnexpected() throws Exception {
//         // given – a processor spy whose private method will be forced to return null
//         DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mic);
//         DefaultProcessor spyProcessor = Mockito.spy(realProcessor);
//         // Stub the private method via Mockito's doAnswer on the spy.
//         Mockito.doAnswer(invocation -> null).when(spyProcessor).determineProcessingPhase(ArgumentMatchers.any());
//         // when / then – invoking addHandler must raise IllegalArgumentException
//         class AnotherDummyModel implements Model {
//         }
//         ModelHandlerFactoryMethod dummyFactory = () -> null;
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> spyProcessor.addHandler(AnotherDummyModel.class, dummyFactory), "addHandler should throw IllegalArgumentException when the processing phase is unexpected.");
//         assertTrue(thrown.getMessage().contains("unexpected value"), "Exception message should indicate an unexpected processing phase.");
//     }

//     @Test
//     @DisplayName("addHandler – processing phase FIRST")
//     void addHandler_processingPhaseFirst() throws Exception {
//         // given – a spy where determineProcessingPhase will return FIRST,
//         // and a mock for the phase‑one filter to verify the call.
//         DefaultProcessor spyProcessor = Mockito.spy(processor);
//         ChainedModelFilter mockPhaseOne = Mockito.mock(ChainedModelFilter.class);
//         // package‑private access
//         spyProcessor.phaseOneFilter = mockPhaseOne;
//         // stub the private method to return ProcessingPhase.FIRST
//         Mockito.doReturn(ProcessingPhase.FIRST).when(spyProcessor).determineProcessingPhase(ArgumentMatchers.any());
//         ModelHandlerFactoryMethod factory = () -> null;
//         // when
//         spyProcessor.addHandler(TestModelFirst.class, factory);
//         // then – map contains the entry and phase‑one filter was told to allow it
//         assertTrue(spyProcessor.modelClassToHandlerMap.containsKey(TestModelFirst.class), "Map must contain the newly added model class.");
//         assertSame(factory, spyProcessor.modelClassToHandlerMap.get(TestModelFirst.class), "Stored factory must be the same instance supplied.");
//         Mockito.verify(mockPhaseOne, Mockito.times(1)).allow(TestModelFirst.class);
//     }

//     @Test
//     @DisplayName("addHandler – processing phase SECOND")
//     void addHandler_processingPhaseSecond() throws Exception {
//         // given – a spy that returns SECOND and a mock for the phase‑two filter
//         DefaultProcessor spyProcessor = Mockito.spy(processor);
//         ChainedModelFilter mockPhaseTwo = Mockito.mock(ChainedModelFilter.class);
//         // package‑private access
//         spyProcessor.phaseTwoFilter = mockPhaseTwo;
//         Mockito.doReturn(ProcessingPhase.SECOND).when(spyProcessor).determineProcessingPhase(ArgumentMatchers.any());
//         ModelHandlerFactoryMethod factory = () -> new TestHandler();
//         // when
//         spyProcessor.addHandler(TestModelSecond.class, factory);
//         // then – map entry and phase‑two filter interaction verified
//         assertTrue(spyProcessor.modelClassToHandlerMap.containsKey(TestModelSecond.class), "Map must contain the newly added model class.");
//         assertSame(factory, spyProcessor.modelClassToHandlerMap.get(TestModelSecond.class), "Stored factory must be the same instance supplied.");
//         Mockito.verify(mockPhaseTwo, Mockito.times(1)).allow(TestModelSecond.class);
//     }

//     @Test
//     @DisplayName("addHandler – null modelClass throws NullPointerException")
//     void addHandler_nullModelClassThrowsNPE() {
//         ModelHandlerFactoryMethod factory = () -> new TestHandler();
//         assertThrows(NullPointerException.class, () -> processor.addHandler(null, factory), "Passing a null modelClass should result in NullPointerException.");
//     }

//     @Test
//     @DisplayName("addHandler – null factory method accepted")
//     void addHandler_nullFactoryAccepted() throws Exception {
//         // given – stub processing phase to FIRST and a mock filter
//         DefaultProcessor spyProcessor = Mockito.spy(processor);
//         ChainedModelFilter mockPhaseOne = Mockito.mock(ChainedModelFilter.class);
//         spyProcessor.phaseOneFilter = mockPhaseOne;
//         Mockito.doReturn(ProcessingPhase.FIRST).when(spyProcessor).determineProcessingPhase(ArgumentMatchers.any());
//         // when – factory method is null
//         spyProcessor.addHandler(TestModelFirst.class, null);
//         // then – map contains a null value and filter was still called
//         assertTrue(spyProcessor.modelClassToHandlerMap.containsKey(TestModelFirst.class), "Map must contain the model class even when factory is null.");
//         assertNull(spyProcessor.modelClassToHandlerMap.get(TestModelFirst.class), "The stored factory method should be null.");
//         Mockito.verify(mockPhaseOne, Mockito.times(1)).allow(TestModelFirst.class);
//     }

//     @Test
//     @DisplayName("addHandler – duplicate handler replacement")
//     void addHandler_duplicateHandlerReplacement() throws Exception {
//         // given – stub processing phase to FIRST and a mock filter
//         DefaultProcessor spyProcessor = Mockito.spy(processor);
//         ChainedModelFilter mockPhaseOne = Mockito.mock(ChainedModelFilter.class);
//         spyProcessor.phaseOneFilter = mockPhaseOne;
//         Mockito.doReturn(ProcessingPhase.FIRST).when(spyProcessor).determineProcessingPhase(ArgumentMatchers.any());
//         ModelHandlerFactoryMethod firstFactory = () -> new FirstHandler();
//         ModelHandlerFactoryMethod secondFactory = () -> new SecondHandler();
//         // when – first registration
//         spyProcessor.addHandler(TestModelFirst.class, firstFactory);
//         // then – map size is 1 and points to firstFactory
//         assertEquals(1, spyProcessor.modelClassToHandlerMap.size(), "Map should contain exactly one entry after first registration.");
//         assertSame(firstFactory, spyProcessor.modelClassToHandlerMap.get(TestModelFirst.class), "Factory should be the first one supplied.");
//         // when – second registration for the same model class
//         spyProcessor.addHandler(TestModelFirst.class, secondFactory);
//         // then – map size unchanged, entry now points to secondFactory,
//         // and the filter was not called a second time (allow should still be once)
//         assertEquals(1, spyProcessor.modelClassToHandlerMap.size(), "Map size must remain 1 after replacing the handler.");
//         assertSame(secondFactory, spyProcessor.modelClassToHandlerMap.get(TestModelFirst.class), "Factory should be replaced by the second one supplied.");
//         Mockito.verify(mockPhaseOne, Mockito.times(1)).allow(TestModelFirst.class);
//     }

//     @Test
//     @DisplayName("addHandler – unexpected processing phase throws IllegalArgumentException")
//     void addHandler_unexpectedProcessingPhaseThrows() throws Exception {
//         // given – a spy where determineProcessingPhase returns null (unexpected)
//         DefaultProcessor spyProcessor = Mockito.spy(processor);
//         Mockito.doReturn(null).when(spyProcessor).determineProcessingPhase(ArgumentMatchers.any());
//         ModelHandlerFactoryMethod factory = () -> new TestHandler();
//         // when / then – IllegalArgumentException with appropriate message
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyProcessor.addHandler(TestModelUnknown.class, factory), "addHandler should throw when processing phase is unexpected.");
//         assertTrue(ex.getMessage().contains("unexpected value"), "Exception message must mention 'unexpected value'.");
//         assertTrue(ex.getMessage().contains(TestModelUnknown.class.getName()), "Exception message must contain the model class name.");
//     }
}