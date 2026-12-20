package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Model#resetForReuse()}.
 */
public class Model_resetForReuse_6_SDTest {

    @Test
    public void testResetForReuse() {
        // create a fresh model instance
        Model model = new Model();

        // register a mock listener so we have observable state
        ModelListener listener = Mockito.mock(ModelListener.class);
        model.addModelListener(listener);

        // sanity‑check: the listener list must contain the mock
        assertEquals("Listener should be registered before reset", 1, model.getModelListeners().size());

        // invoke the method under test
        model.resetForReuse();

        // after reset the internal listener collection must be cleared
        assertTrue("Listener list must be empty after resetForReuse()", model.getModelListeners().isEmpty());

        // calling resetForReuse a second time must be safe (idempotent)
        model.resetForReuse();
    }
}
