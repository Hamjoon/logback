package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Unit test for {@link DefineModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The factory method returns a non‑null instance of {@code DefineModelHandler}.</li>
 *   <li>The supplied {@link Context} and {@link ModelInterpretationContext} are stored inside the handler.</li>
 *   <li>The {@code start()} / {@code stop()} lifecycle methods can be invoked without throwing.</li>
 * </ul>
 */
public class DefineModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the dependencies required by the factory method.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method.
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockIc);

        // Assert: basic sanity checks.
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be a DefineModelHandler", handler,
                Matchers.instanceOf(DefineModelHandler.class));

        // Assert: the handler keeps a reference to the supplied Context.
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler must store the supplied Context", mockContext, storedContext);

        // Assert: the handler keeps a reference to the supplied ModelInterpretationContext.
        Field icField = DefineModelHandler.class.getDeclaredField("ic");
        icField.setAccessible(true);
        Object storedIc = icField.get(handler);
        assertSame("Handler must store the supplied ModelInterpretationContext", mockIc, storedIc);

        // Assert: start/stop methods exist and can be called without throwing.
        Method startMethod = DefineModelHandler.class.getMethod("start");
        Method stopMethod = DefineModelHandler.class.getMethod("stop");

        // invoke start()
        startMethod.invoke(handler);
        // invoke stop()
        stopMethod.invoke(handler);
        // If no exception is thrown the test passes.
    }
}
