package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Model#resetForReuse()}.
 */
public class Model_resetForReuse_6_SDTest {

    @Test
    public void testResetForReuse() throws Exception {
        // create a fresh model instance
        Model model = new Model();

        // register a mock listener so we have observable state
        Model.ModelListener listener = Mockito.mock(Model.ModelListener.class);
        model.addModelListener(listener);

        // use reflection to access the internal listener list
        Field listenersField = Model.class.getDeclaredField("modelListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model.ModelListener> listeners = (List<Model.ModelListener>) listenersField.get(model);

        // sanity‑check: the listener list must contain the mock
        assertEquals("Listener should be registered before reset", 1, listeners.size());

        // invoke the method under test
        model.resetForReuse();

        // after reset the internal listener collection must be cleared
        listeners = (List<Model.ModelListener>) listenersField.get(model);
        assertTrue("Listener list must be empty after resetForReuse()", listeners.isEmpty());

        // calling resetForReuse a second time must be safe (idempotent)
        model.resetForReuse();
    }
}
