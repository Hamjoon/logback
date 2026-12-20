package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Unit test for {@link SaxEventInterpreter#callBeginAction(Action, String, Attributes)}.
 *
 * The test verifies two behaviours:
 * <ul>
 *   <li>When a non‑null {@link Action} is supplied, its {@code begin} method is invoked with the
 *       interpreter's {@link Context}, the supplied tag name and the supplied {@link Attributes}.</li>
 *   <li>When a {@code null} action is supplied, the method returns silently without throwing an
 *       exception.</li>
 * </ul>
 *
 * The test uses Mockito to create mock objects for {@link Context}, {@link Action} and
 * {@link Attributes}.
 */
public class SaxEventInterpreter_callBeginAction_13_STest {

    @Test
    public void testCallBeginAction() {
        // Arrange: create interpreter and inject a mock Context
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Context mockContext = Mockito.mock(Context.class);
        interpreter.setContext(mockContext);

        // Mock Action and Attributes for the positive test case
        Action mockAction = Mockito.mock(Action.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String tagName = "sampleTag";

        // Act: invoke callBeginAction with a non‑null Action
        interpreter.callBeginAction(mockAction, tagName, mockAttributes);

        // Assert: verify that Action.begin was called exactly once with the expected arguments
        Mockito.verify(mockAction, Mockito.times(1)).begin(mockContext, tagName, mockAttributes);

        // Act & Assert: invoking with a null Action must not throw any exception
        interpreter.callBeginAction(null, tagName, mockAttributes);
        // If no exception is thrown the test passes for this branch.
    }
}
