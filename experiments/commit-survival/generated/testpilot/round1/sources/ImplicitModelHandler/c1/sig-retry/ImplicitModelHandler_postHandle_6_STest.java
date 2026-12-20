package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link ImplicitModelHandler#postHandle(Object, Model)}.
 *
 * The contract of {@code postHandle} is that it only acts on {@link ImplicitModel}
 * instances. When a generic {@link Model} (i.e. not an {@code ImplicitModel}) is
 * supplied, the method must not interact with the {@code ModelInterpretationContext}
 * at all. This test verifies that behaviour.
 *
 * The test uses reflection to avoid a direct compile‑time dependency on
 * {@code ModelInterpretationContext}, which is not present in the current
 * class‑path version of Logback.
 */
public class ImplicitModelHandler_postHandle_6_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: mock the dependencies required by the handler's constructor
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(context, cache);

        // Arrange: create a mock of the (missing) ModelInterpretationContext class via reflection
        Class<?> micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        Object mic = Mockito.mock(micClass);

        // Arrange: a generic (non‑implicit) model
        Model genericModel = Mockito.mock(Model.class); // not an ImplicitModel

        // Act: invoke the method under test using reflection
        java.lang.reflect.Method postHandleMethod =
                ImplicitModelHandler.class.getMethod("postHandle", micClass, Model.class);
        postHandleMethod.invoke(handler, mic, genericModel);

        // Assert: the handler must not have called any method on the context
        verifyNoInteractions(mic);
    }
}
