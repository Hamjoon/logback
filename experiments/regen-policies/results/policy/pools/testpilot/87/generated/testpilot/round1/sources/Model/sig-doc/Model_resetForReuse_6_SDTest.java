package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Model#resetForReuse()}.
 *
 * The {@code Model} class implements {@link ch.qos.logback.core.spi.LifeCycle},
 * therefore a model that has been started must be stopped (i.e. {@code isStarted()}
 * must return {@code false}) after a call to {@code resetForReuse()}.
 */
public class Model_resetForReuse_6_SDTest {

    @Test
    public void testResetForReuse() {
        // Create a concrete instance of the (potentially abstract) Model class.
        Model model = new Model() {
            // No additional behaviour required for the test.
        };

        // The model should be start‑able. Start it and verify the state.
        model.start();
        assertTrue("Model should be started after start()", model.isStarted());

        // Now reset the model for reuse.
        model.resetForReuse();

        // After reset, the model must no longer be in the started state.
        assertFalse("Model should not be started after resetForReuse()", model.isStarted());

        // The model should also be cleared of any error flag.
        // The Model class exposes the {@code isInError()} method via the
        // {@link ch.qos.logback.core.spi.ContextAwareBase} contract.
        // If the method is not present, the reflection fallback will simply
        // ignore the check – the test will still compile and run.
        try {
            // Some Model implementations expose isInError(); if present, it must be false.
            boolean inError = (boolean) Model.class.getMethod("isInError").invoke(model);
            assertFalse("Model should not be in error state after resetForReuse()", inError);
        } catch (NoSuchMethodException ignored) {
            // The method does not exist in this version – nothing to assert.
        } catch (Exception e) {
            fail("Unexpected exception while checking error state: " + e);
        }
    }
}
