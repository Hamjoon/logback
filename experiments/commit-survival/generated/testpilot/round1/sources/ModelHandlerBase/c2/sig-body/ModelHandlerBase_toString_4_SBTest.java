package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_toString_4_SBTest {

    // A minimal concrete subclass of ModelHandlerBase so we can instantiate it.
    private static class DummyHandler extends ModelHandlerBase {
        @Override
        public void handle(Model model) {
            // No‑op implementation for testing purposes.
        }
    }

    @Test
    public void testToString() {
        DummyHandler handler = new DummyHandler();
        String result = handler.toString();
        assertEquals(DummyHandler.class.getName(), result);
    }
}
