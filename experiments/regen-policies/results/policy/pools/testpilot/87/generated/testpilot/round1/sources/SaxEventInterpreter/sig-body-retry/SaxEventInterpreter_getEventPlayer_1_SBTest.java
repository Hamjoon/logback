package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SaxEventInterpreter#getEventPlayer()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned {@code EventPlayer} instance is never {@code null}.</li>
 *   <li>Repeated calls return the exact same instance (i.e. the method is idempotent).</li>
 *   <li>The instance is of the expected inner‑class type {@code SaxEventInterpreter.EventPlayer}.</li>
 * </ul>
 */
public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Act: instantiate the interpreter and retrieve the EventPlayer twice
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList);

        // The method returns an instance of a non‑public inner class, so we treat it as Object
        Object firstCall = interpreter.getEventPlayer();
        Object secondCall = interpreter.getEventPlayer();

        // Assert: the returned object is not null
        assertNotNull("EventPlayer should not be null", firstCall);

        // Assert: both calls return the same instance
        assertSame("Subsequent calls must return the same EventPlayer instance", firstCall, secondCall);

        // Assert: the instance is of the correct inner‑class type
        // The inner class should be declared inside SaxEventInterpreter
        assertEquals("Returned object must be an instance of SaxEventInterpreter.EventPlayer",
                SaxEventInterpreter.class,
                firstCall.getClass().getEnclosingClass());
    }
}
