package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_markAsHandled_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
        // Ensure the model starts in a known state
        // (handled defaults to false, but we set it explicitly for clarity)
        // The Model class does not expose a setter for 'handled', so we rely on the default.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        model = null;
    }

    @Test
    void markAsHandled_setsHandledFlagToTrue() {
        // Given: a newly created model that has not been handled yet
        assertFalse(model.isHandled(), "Precondition: model should not be handled");
        // When: markAsHandled() is invoked
        model.markAsHandled();
        // Then: the handled flag must be true
        assertTrue(model.isHandled(), "Model should be marked as handled after markAsHandled()");
    }

    @Test
    void markAsHandled_isIdempotent() {
        // Given: model already marked as handled
        model.markAsHandled();
        assertTrue(model.isHandled(), "Precondition: model should be handled");
        // When: markAsHandled() is called again
        model.markAsHandled();
        // Then: the handled flag remains true and no side‑effects occur
        assertTrue(model.isHandled(), "Handled flag should stay true after repeated calls");
    }

    @Test
    void markAsHandled_doesNotAffectOtherState() {
        // Given: model with some other state set
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("sample body");
        Model sub = new Model();
        sub.setTag("subTag");
        model.addSubModel(sub);
        // Ensure initial conditions
        assertEquals("testTag", model.getTag());
        assertEquals(42, model.getLineNumber());
        assertEquals("sample body", model.getBodyText());
        assertEquals(1, model.getSubModels().size());
        // When: markAsHandled() is invoked
        model.markAsHandled();
        // Then: other properties remain unchanged
        assertEquals("testTag", model.getTag());
        assertEquals(42, model.getLineNumber());
        assertEquals("sample body", model.getBodyText());
        assertEquals(1, model.getSubModels().size());
        assertTrue(model.isHandled(), "Handled flag should be true");
    }

    @Test
    void markAsHandled_affectsIsUnhandled() {
        // Given: a fresh model is considered unhandled
        assertTrue(model.isUnhandled(), "New model should be unhandled");
        // When: it is marked as handled
        model.markAsHandled();
        // Then: isUnhandled must return false
        assertFalse(model.isUnhandled(), "Model should not be unhandled after markAsHandled()");
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void markAsHandled_idempotentWithVariousInitialHandledState(boolean initialHandled) {
        // This test demonstrates idempotence even if the internal state is manipulated via reflection.
        // We set the private 'handled' field directly to simulate different starting points.
        try {
            var field = Model.class.getDeclaredField("handled");
            field.setAccessible(true);
            field.setBoolean(model, initialHandled);
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while setting up test", e);
        }
        // Pre‑condition check
        assertEquals(initialHandled, model.isHandled(), "Precondition: handled flag should match the injected value");
        // When: markAsHandled() is called twice
        model.markAsHandled();
        model.markAsHandled();
        // Then: handled must be true regardless of the initial value
        assertTrue(model.isHandled(), "Handled flag must be true after calling markAsHandled()");
    }

    @Test
    void resetForReuse_clearsHandledFlagAfterMarkAsHandled() {
        // Given: model has been marked as handled
        model.markAsHandled();
        assertTrue(model.isHandled(), "Precondition: model should be handled");
        // When: resetForReuse() is invoked
        model.resetForReuse();
        // Then: handled flag should be cleared (false) and the model becomes unhandled again
        assertFalse(model.isHandled(), "Handled flag should be cleared after resetForReuse()");
        assertTrue(model.isUnhandled(), "Model should be unhandled after resetForReuse()");
    }
}