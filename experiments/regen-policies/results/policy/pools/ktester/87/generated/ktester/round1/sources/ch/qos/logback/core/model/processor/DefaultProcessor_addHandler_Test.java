import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_addHandler_Test {

    /**
     * Mocked Logback context – no real behaviour is required for these tests.
     */
    @Mock
    Context mockContext;

    /**
     * The object under test.
     */
//     DefaultProcessor processor;

    /**
     * A real {@link ModelInterpretationContext} – it only needs a {@link Context}.
     */
//     ModelInterpretationContext mic;

    class DummyModel extends Model {
    }

//     class DummyModel extends Model {
    }

    /* --------------------------------------------------------------------- *
     * Helper model classes used only for testing – they extend Model.      *
     * --------------------------------------------------------------------- */
    static class FirstModel extends Model {
    }

    static class SecondModel extends Model {
    }

    static class UnknownModel extends Model {
    }

    static class ValidModel extends Model {
    }

//     class DummyModel extends Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC and processor before each test to avoid cross‑test contamination.
//         mic = new ModelInterpretationContext(mockContext);
//         processor = new DefaultProcessor(mockContext, mic);
    }

    /* --------------------------------------------------------------------- *
    Parameterised tests for the two normal processing phases.           *
    ---------------------------------------------------------------------
     */
    private static Stream<Arguments> firstPhaseProvider() {
        return Stream.of(Arguments.of(DefaultProcessor_addHandler_Test.FirstModel.class, "firstFactory"));
    }

    private static Stream<Arguments> secondPhaseProvider() {
        return Stream.of(Arguments.of(DefaultProcessor_addHandler_Test.SecondModel.class, "secondFactory"));
    }

    /**
     * Verifies that a recognised model class (e.g. {@code ImportModel}) is stored
     * in the internal handler map after {@code addHandler} is invoked.
     */
    @Test
    void addHandler_registersHandlerForKnownModel() {
        // GIVEN – a factory method mock (the concrete return value is irrelevant for this test)
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // WHEN – the handler is added for a model class that the processor knows about
        processor.addHandler(ImportModel.class, factoryMethod);
        // THEN – the internal map contains the association
        assertTrue(processor.modelClassToHandlerMap.containsKey(ImportModel.class), "Handler map should contain the ImportModel key after addHandler");
        assertEquals(factoryMethod, processor.modelClassToHandlerMap.get(ImportModel.class), "The stored factory method must be the same instance that was supplied");
    }

    /**
     * Verifies that {@code addHandler} throws an {@link IllegalArgumentException}
     * when the processor cannot determine a valid processing phase for the supplied
     * model class.
     */
    @Test
    void addHandler_throwsExceptionForUnknownModel() {
        // GIVEN – a dummy model class that is not part of Logback's known model hierarchy
        class DummyModel extends Model {
        }
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        // WHEN / THEN – an IllegalArgumentException is expected
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.addHandler(DummyModel.class, factoryMethod));
        // The exception message should contain the class name for easier debugging
        assertTrue(ex.getMessage().contains(DummyModel.class.getName()), "Exception message should mention the unknown model class");
    }

    /**
     * Verifies that a model class mapped to {@link ProcessingPhase#FIRST}
     * is stored in the handler map and allowed by the phase‑one filter.
     */
//     @ParameterizedTest
//     @MethodSource("firstPhaseProvider")
//     void addHandler_FirstProcessingPhase(Class<? extends Model> modelClass, String factoryName) {
//         ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class, factoryName);
//         // Use a processor that forces the FIRST phase for the supplied class.
//         DefaultProcessor p = new DefaultProcessor(mockContext, mic) {
// 
//             @Override
//             protected ProcessingPhase determineProcessingPhase(Class<? extends Model> mc) {
//                 return ProcessingPhase.FIRST;
//             }
//         };
//         p.addHandler(modelClass, factory);
//         assertEquals(factory, p.modelClassToHandlerMap.get(modelClass), "Factory should be stored in the map");
//         assertTrue(p.getPhaseOneFilter().isAllowed(modelClass), "Phase‑one filter must allow the model class");
//     }

    /**
     * Verifies that a model class mapped to {@link ProcessingPhase#SECOND}
     * is stored in the handler map and allowed by the phase‑two filter.
     */
//     @ParameterizedTest
//     @MethodSource("secondPhaseProvider")
//     void addHandler_SecondProcessingPhase(Class<? extends Model> modelClass, String factoryName) {
//         ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class, factoryName);
//         // Processor that forces the SECOND phase.
//         DefaultProcessor p = new DefaultProcessor(mockContext, mic) {
// 
//             @Override
//             protected ProcessingPhase determineProcessingPhase(Class<? extends Model> mc) {
//                 return ProcessingPhase.SECOND;
//             }
//         };
//         p.addHandler(modelClass, factory);
//         assertEquals(factory, p.modelClassToHandlerMap.get(modelClass), "Factory should be stored in the map");
//         assertTrue(p.getPhaseTwoFilter().isAllowed(modelClass), "Phase‑two filter must allow the model class");
//     }

    /* --------------------------------------------------------------------- *
    Unexpected processing phase – the default implementation throws      *
    IllegalArgumentException for unknown model classes.                 *
    ---------------------------------------------------------------------
     */
    @Test
    void addHandler_UnexpectedProcessingPhase() {
        ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class);
        // The real processor will throw IllegalArgumentException for an unknown model.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.addHandler(UnknownModel.class, factory));
        assertTrue(ex.getMessage().contains("unexpected value"), "Exception message should mention 'unexpected value'");
        assertTrue(ex.getMessage().contains(DefaultProcessor_addHandler_Test.UnknownModel.class.getName()), "Exception message should contain the unknown model class name");
    }

    /* --------------------------------------------------------------------- *
    Null parameter handling                                               *
    ---------------------------------------------------------------------
     */
    @Test
    void addHandler_NullModelClass() {
        ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class);
        assertThrows(NullPointerException.class, () -> processor.addHandler(null, factory), "Passing a null modelClass should result in NPE");
    }

    @Test
    void addHandler_NullFactoryMethod() {
        ModelHandlerFactoryMethod factory = null;
        // FirstModel is known to be in the FIRST phase via the real implementation.
        processor.addHandler(DefaultProcessor_addHandler_Test.FirstModel.class, factory);
        assertTrue(processor.modelClassToHandlerMap.containsKey(DefaultProcessor_addHandler_Test.FirstModel.class), "Map must contain the key even when the factory is null");
        assertNull(processor.modelClassToHandlerMap.get(DefaultProcessor_addHandler_Test.FirstModel.class), "Stored value should be null");
        assertTrue(processor.getPhaseOneFilter().allow(DefaultProcessor_addHandler_Test.FirstModel.class), "Filter must still be updated");
    }

    /* --------------------------------------------------------------------- *
    Over‑writing an existing mapping                                      *
    ---------------------------------------------------------------------
     */
    @Test
    void addHandler_OverwriteExistingMapping() {
        ModelHandlerFactoryMethod firstFactory = mock(ModelHandlerFactoryMethod.class, "first");
        ModelHandlerFactoryMethod secondFactory = mock(ModelHandlerFactoryMethod.class, "second");
        processor.addHandler(DefaultProcessor_addHandler_Test.FirstModel.class, firstFactory);
        assertEquals(firstFactory, processor.modelClassToHandlerMap.get(DefaultProcessor_addHandler_Test.FirstModel.class));
        // Second registration – same model class, different factory.
        processor.addHandler(DefaultProcessor_addHandler_Test.FirstModel.class, secondFactory);
        assertEquals(secondFactory, processor.modelClassToHandlerMap.get(DefaultProcessor_addHandler_Test.FirstModel.class), "Second factory should overwrite the first one");
        assertTrue(processor.getPhaseOneFilter().allow(DefaultProcessor_addHandler_Test.FirstModel.class), "Filter must still allow the model class");
    }

    /* --------------------------------------------------------------------- *
    determineProcessingPhase returns null – triggers NPE in switch.     *
    ---------------------------------------------------------------------
     */
//     @Test
//     void addHandler_DetermineProcessingPhaseReturnsNull() {
//         ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class);
//         DefaultProcessor p = new DefaultProcessor(mockContext, mic) {
// 
//             @Override
//             protected ProcessingPhase determineProcessingPhase(Class<? extends Model> mc) {
//                 // simulate broken implementation
//                 return null;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> p.addHandler(ValidModel.class, factory), "Switch on a null enum should throw NPE");
//     }

    /* --------------------------------------------------------------------- *
    determineProcessingPhase throws RuntimeException – should propagate *
    ---------------------------------------------------------------------
     */
//     @Test
//     void addHandler_DetermineProcessingPhaseThrowsRuntimeException() {
//         ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class);
//         DefaultProcessor p = new DefaultProcessor(mockContext, mic) {
// 
//             @Override
//             protected ProcessingPhase determineProcessingPhase(Class<? extends Model> mc) {
//                 throw new IllegalStateException("boom");
//             }
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> p.addHandler(ValidModel.class, factory));
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- *
    getPhaseOneFilter returns null – NPE when allow() is invoked.       *
    ---------------------------------------------------------------------
     */
//     @Test
//     void addHandler_GetPhaseOneFilterReturnsNull() {
//         ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class);
//         DefaultProcessor p = new DefaultProcessor(mockContext, mic) {
// 
//             @Override
//             public ChainedModelFilter getPhaseOneFilter() {
//                 // simulate missing filter
//                 return null;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> p.addHandler(FirstModel.class, factory), "Calling allow() on a null filter should throw NPE");
//     }

    /* --------------------------------------------------------------------- *
    getPhaseTwoFilter returns null – NPE when allow() is invoked.       *
    ---------------------------------------------------------------------
     */
//     @Test
//     void addHandler_GetPhaseTwoFilterReturnsNull() {
//         ModelHandlerFactoryMethod factory = mock(ModelHandlerFactoryMethod.class);
//         DefaultProcessor p = new DefaultProcessor(mockContext, mic) {
// 
//             @Override
//             public ChainedModelFilter getPhaseTwoFilter() {
//                 // simulate missing filter
//                 return null;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> p.addHandler(SecondModel.class, factory), "Calling allow() on a null filter should throw NPE");
//     }
}