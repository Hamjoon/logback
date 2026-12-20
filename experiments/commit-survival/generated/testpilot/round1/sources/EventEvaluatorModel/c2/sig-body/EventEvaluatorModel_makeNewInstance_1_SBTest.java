package ch.qos.logback.core.model;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class EventEvaluatorModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a source instance
        EventEvaluatorModel source = new EventEvaluatorModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = EventEvaluatorModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(source);

        // Assert: result is a non‑null EventEvaluatorModel and a different object
        assertNotNull("makeNewInstance() should not return null", result);
        assertThat("Result should be an instance of EventEvaluatorModel",
                result, Matchers.instanceOf(EventEvaluatorModel.class));
        assertNotSame("Result should be a new instance, not the same as the source",
                source, result);
    }
}
