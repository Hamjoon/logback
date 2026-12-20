package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_getSiftModel_Test {

    /**
     * The factory under test.
     */
    private AppenderFactoryUsingSiftModel<Object> factory;

    /**
     * The original model supplied to the constructor.
     */
    private SiftModel originalModel;

    /**
     * Mocked Logback context – required to build a {@link ModelInterpretationContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * The MIC (model‑interpretation‑context) used for the factory construction.
     */
    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // 1️⃣ Build the MIC – it only needs a (mocked) Context.
        mic = new ModelInterpretationContext(mockContext);
        // 2️⃣ Create a concrete Model instance that the factory can duplicate.
        originalModel = new SiftModel();
        // 3️⃣ Instantiate the factory with the MIC, the model and a dummy discriminating key.
        factory = new AppenderFactoryUsingSiftModel<>(mic, originalModel, "dummyKey");
    }

    @Test
    void getSiftModel_returnsModelProvidedViaConstructor() {
        // GIVEN – the factory has been created in @BeforeEach
        // WHEN
        Model returnedModel = factory.getSiftModel();
        // THEN
        assertNotNull(returnedModel, "The returned model must not be null");
        // The factory stores a *duplicate* of the supplied model; we at least verify that
        // the returned instance is of the same concrete type.
        assertEquals(originalModel.getClass(), returnedModel.getClass(), "The returned model should be of the same concrete type as the original");
        // It should not be the very same object reference (duplicate creates a copy).
        assertNotSame(originalModel, returnedModel, "The returned model should be a duplicate, not the original instance");
    }

    /**
     * Ensure that repeated calls to {@code getSiftModel()} return the exact same
     * duplicated instance (i.e. the method is idempotent and does not create a new copy each time).
     */
    @Test
    void getSiftModel_isIdempotent() {
        // WHEN
        Model firstCall = factory.getSiftModel();
        Model secondCall = factory.getSiftModel();
        // THEN
        assertSame(firstCall, secondCall, "Multiple invocations should return the same Model instance");
    }

    /**
     * Use reflection to confirm that the internal {@code siftModel} field holds the
     * instance returned by {@code getSiftModel()}. This guards against accidental
     * changes to the implementation that might return a new object each call.
     */
    @Test
    void getSiftModel_matchesInternalField_viaReflection() throws Exception {
        // Obtain the private field 'siftModel' from the factory class.
        Field siftModelField = AppenderFactoryUsingSiftModel.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        // Retrieve the value stored in the private field.
        Model internalModel = (Model) siftModelField.get(factory);
        // The public accessor should return exactly this internal instance.
        Model viaGetter = factory.getSiftModel();
        assertSame(internalModel, viaGetter, "The model returned by getSiftModel() must be the same instance stored internally");
    }
}
