package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.util.Map;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.ParamModelHandler;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_Test {

    /**
     * The factory under test.
     */
    private AppenderFactoryUsingSiftModel<Object> factory;

    /**
     * Mocked parent ModelInterpretationContext.
     */
    private ModelInterpretationContext parentMic;

    /**
     * Mocked sift model (the content of the <sift> element).
     */
    @Mock
    private Model siftModel;

    /**
     * A dummy discriminating key – its concrete value is not relevant for the test.
     */
    private static final String DISC_KEY = "testKey";

    @BeforeEach
    void setupBeforeEach(@Mock Context mockContext) {
        /*
         * Build a real ModelInterpretationContext that wraps the mocked Context.
         * The constructor does not perform any I/O – it only prepares internal
         * data structures, which is sufficient for the unit‑test.
         */
        parentMic = new ModelInterpretationContext(mockContext);
        /*
         * Create the factory instance using the real parent MIC, the mocked
         * sift model and a dummy discriminating key.
         */
        factory = new AppenderFactoryUsingSiftModel<>(parentMic, siftModel, DISC_KEY);
    }

    /**
     * Returns the {@link ModelInterpretationContext} used inside the supplied
     * {@link SiftProcessor}.  The processor does not expose it publicly, so we
     * fall back to reflection (field name “mic” is used in Logback source).
     */
    private static ModelInterpretationContext getMicFromProcessor(SiftProcessor<?> processor) {
        // Try a public accessor first (some Logback versions expose it)
        try {
            return (ModelInterpretationContext) processor.getClass().getMethod("getModelInterpretationContext").invoke(processor);
        } catch (Exception ignored) {
            // fall back to reflection
            return getPrivateField(processor, "mic");
        }
    }

    /**
     * Verifies that {@code getSiftingModelProcessor(String)} returns a non‑null
     * {@link SiftProcessor} instance.  The concrete type of the processor is
     * part of the public API, therefore checking the instance type is a valid
     * assertion.  The method is also exercised with a sample discriminating
     * value to ensure it does not throw.
     */
    @Test
    void getSiftingModelProcessor_returnsNonNullProcessor() throws JoranException {
        // given
        String discriminatingValue = "sampleValue";
        // when
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor(discriminatingValue);
        // then
        assertNotNull(processor, "Processor should not be null");
        assertTrue(processor instanceof SiftProcessor, "Returned object should be an instance of SiftProcessor");
    }

    /**
     * A secondary sanity check that the processor can be used to add a handler
     * for a model class that is not already registered.  This indirectly proves
     * that the internal handler registry is functional without accessing private
     * state.
     */
    @Test
    void getSiftingModelProcessor_allowsAdditionalHandlerRegistration() throws JoranException {
        // given
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("anyValue");
        // when – register a dummy handler for a model class that is not part of the
        // default set (e.g., Model.class).  The lambda matches the expected
        // functional interface (Context, ModelInterpretationContext) -> ModelHandler.
        processor.addHandler(Model.class, (c, mic) -> null);
        // then – no exception means the registration succeeded.
        assertNotNull(processor, "Processor should still be usable after adding a custom handler");
        Map<Class<?>, ?> handlerMap = getHandlerMap(processor);
        assertTrue(handlerMap.containsKey(Model.class), "Custom handler for Model.class should be present");
    }

    /**
     * Retrieves a private field value from the given object.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
        }
    }

    /**
     * Returns the internal handler map of a {@link SiftProcessor}.  The map is
     * stored in a private field named “handlerMap” in the Logback source.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, ?> getHandlerMap(SiftProcessor<?> processor) {
        return getPrivateField(processor, "handlerMap");
    }

    @Test
    void getSiftingModelProcessor_ModelInterpretationContext_behaviour() throws JoranException {
        // given
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("any");
        // when
        ModelInterpretationContext mic = getMicFromProcessor(processor);
        boolean result = mic.hasDependers("whateverName");
        // then
        assertTrue(result, "hasDependers should always return true regardless of argument");
    }

    @Test
    void getSiftingModelProcessor_handlerRegistrationVerification() throws JoranException {
        // when
        SiftProcessor<Object> processor = factory.getSiftingModelProcessor("test");
        // then – inspect the internal map via reflection
        Map<Class<?>, ?> handlerMap = getHandlerMap(processor);
        assertNotNull(handlerMap, "Handler map must not be null");
        assertEquals(5, handlerMap.size(), "Exactly five handlers should be registered");
        // Expected mappings
        assertTrue(handlerMap.containsKey(ParamModel.class), "ParamModel handler missing");
        assertTrue(handlerMap.containsKey(PropertyModel.class), "PropertyModel handler missing");
        assertTrue(handlerMap.containsKey(ImplicitModel.class), "ImplicitModel handler missing");
        assertTrue(handlerMap.containsKey(AppenderModel.class), "AppenderModel handler missing");
        assertTrue(handlerMap.containsKey(SiftModel.class), "SiftModel handler missing");
        // Verify that the factories are the expected static methods
        // (We cannot invoke the factories directly, but we can compare the
        //  class of the stored lambda to the expected method reference class.)
        // This is a best‑effort check; if the internal representation changes,
        // the test will need to be updated.
        Object paramFactory = handlerMap.get(ParamModel.class);
        assertNotNull(paramFactory, "ParamModel factory must be null");
        assertEquals(ParamModelHandler.class, paramFactory.getClass().getEnclosingClass(), "ParamModel factory should be created by ParamModelHandler.makeInstance");
    }

    @Test
    void getSiftingModelProcessor_nullContext_throwsNPE() throws Exception {
        // set the private 'context' field to null via reflection
        Field ctxField = AppenderFactoryUsingSiftModel.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(factory, null);
        // when / then
        assertThrows(NullPointerException.class, () -> factory.getSiftingModelProcessor("anyString"), "When factory.context is null, getSiftingModelProcessor should throw NPE");
    }

    @Test
    void getSiftingModelProcessor_nullParentMic_throwsException() throws Exception {
        // set the protected 'parentMic' field to null via reflection
        Field parentField = AppenderFactoryUsingSiftModel.class.getDeclaredField("parentMic");
        parentField.setAccessible(true);
        parentField.set(factory, null);
        // when / then – the constructor of ModelInterpretationContext validates the argument
        // actual type may be IllegalArgumentException or NPE
        assertThrows(RuntimeException.class, () -> factory.getSiftingModelProcessor("testValue"), "When parentMic is null, constructing the anonymous ModelInterpretationContext should fail");
    }

    @Test
    void getSiftingModelProcessor_handlerFactoryThrows_propagatesException() {
        // Mock the static factory method to throw an unchecked exception
        try (MockedStatic<ParamModelHandler> mocked = mockStatic(ParamModelHandler.class)) {
            mocked.when(() -> ParamModelHandler.makeInstance(any(), any())).thenThrow(new RuntimeException("Factory failure"));
            // when / then
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.getSiftingModelProcessor("dummy"), "Exception from handler factory should propagate");
            assertEquals("Factory failure", thrown.getMessage());
        }
    }
}
