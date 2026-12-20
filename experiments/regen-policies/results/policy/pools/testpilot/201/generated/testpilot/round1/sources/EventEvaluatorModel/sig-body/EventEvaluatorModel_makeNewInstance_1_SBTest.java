package ch.qos.logback.core.model;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link EventEvaluatorModel}.
 * The method should create a brand‑new {@link EventEvaluatorModel} instance that is
 * distinct from the caller.
 */
public class EventEvaluatorModel_makeNewInstance_1_SBTest {

    /**
     * Verifies that {@code makeNewInstance()} returns a non‑null instance of the same
     * concrete type and that it is not the same object as the source instance.
     *
     * @throws Exception if reflection fails
     */
    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a source model instance
        EventEvaluatorModel source = new EventEvaluatorModel();

        // Act: invoke the protected method via reflection
        Method makeNewInstanceMethod = EventEvaluatorModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(source);

        // Assert: result is non‑null, of the correct type, and a different instance
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of EventEvaluatorModel",
                result instanceof EventEvaluatorModel);
        assertNotSame("Result should be a new instance, not the original",
                source, result);
    }
}
