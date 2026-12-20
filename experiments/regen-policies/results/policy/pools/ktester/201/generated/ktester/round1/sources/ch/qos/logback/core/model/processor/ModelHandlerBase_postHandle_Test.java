package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import static org.mockito.Mockito.verifyNoInteractions;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_postHandle_Test {

    /**
     * Shared {@link Context} used for all tests.
     */
    private static Context staticContext;

    /**
     * Fresh {@link ModelInterpretationContext} for each test.
     */
    private ModelInterpretationContext mic;

    /**
     * A concrete, minimal implementation of the abstract {@link ModelHandlerBase}.
     */
    private DummyHandler handler;

    /**
     * A mock {@link Model} used to verify that {@code postHandle} does not interact with it.
     */
    @Mock
    private Model mockModel;

    /**
     * Simple {@link Context} implementation required only to satisfy the constructor
     * of {@link ModelHandlerBase}. Using the concrete class from Logback avoids the need
     * for additional mocking.
     */
//     private static class ContextBase extends Context {
        // No additional behaviour needed for the tests.
    }

    /**
     * Minimal concrete subclass of {@link ModelHandlerBase} used only for testing
     * the default {@code postHandle} implementation.
     */
    private static class DummyHandler extends ModelHandlerBase {

        DummyHandler(Context context) {
            // ModelHandlerBase expects a Context in its constructor.
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op – not relevant for postHandle tests.
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            // Return the most generic type; the test does not rely on this.
            return Model.class;
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            // Accept any model – again, not relevant for the postHandle tests.
            return true;
        }

        @Override
        public String toString() {
            return "DummyHandler";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use Logback's concrete ContextBase implementation.
//         staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(staticContext);
        handler = new DummyHandler(staticContext);
        // Mockito will inject a fresh mockModel for every test method.
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nullify the static reference to help GC in long‑running test suites.
        staticContext = null;
    }

    @Test
    void postHandleDoesNothingWhenModelIsProvided() throws ModelHandlerException {
        // Act – call the method under test
        handler.postHandle(mic, mockModel);
        // Assert – no exception is thrown and the mock model has no interactions
        // (i.e., the default implementation does not touch the model).
        assertTrue(true, "postHandle completed without throwing");
        // Verify that the mock was not interacted with.
        verifyNoInteractions(mockModel);
    }

    @Test
    void postHandleAcceptsNullModel() throws ModelHandlerException {
        // Act & Assert – calling with a null model must not throw NPE.
        assertDoesNotThrow(() -> handler.postHandle(mic, null), "postHandle should tolerate a null Model argument");
    }

    @Test
    void postHandleAcceptsNullInterpretationContext() throws ModelHandlerException {
        // Act & Assert – calling with a null ModelInterpretationContext must not throw.
        assertDoesNotThrow(() -> handler.postHandle(null, mockModel), "postHandle should tolerate a null ModelInterpretationContext argument");
    }

    @Test
    void postHandleAcceptsBothArgumentsNull() throws ModelHandlerException {
        // Act & Assert – both arguments null must be safe.
        assertDoesNotThrow(() -> handler.postHandle(null, null), "postHandle should tolerate both arguments being null");
    }
}