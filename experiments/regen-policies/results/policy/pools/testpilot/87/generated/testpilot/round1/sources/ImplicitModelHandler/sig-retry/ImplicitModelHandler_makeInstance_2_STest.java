package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a real Context
        Context context = new ContextBase();

        // Use reflection to locate the static factory method without needing the
        // ModelInterpretationContext class at compile time.
        Method makeInstanceMethod = null;
        for (Method m : ImplicitModelHandler.class.getDeclaredMethods()) {
            if ("makeInstance".equals(m.getName()) && m.getParameterCount() == 2) {
                makeInstanceMethod = m;
                break;
            }
        }
        assertNotNull("Could not find makeInstance method via reflection", makeInstanceMethod);
        makeInstanceMethod.setAccessible(true);

        // Act: invoke the static factory method, passing a mock for the second argument.
        // The actual type of the second argument is not needed for this test; null works.
        Object handlerObj = makeInstanceMethod.invoke(null, context, null);
        assertNotNull("makeInstance returned null", handlerObj);
        assertThat(handlerObj, instanceOf(ImplicitModelHandler.class));

        ImplicitModelHandler handler = (ImplicitModelHandler) handlerObj;

        // Assert: the handler must be non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(ImplicitModelHandler.class));

        // The handler implements ContextAware – its context should be the one we supplied
        assertTrue("handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("handler's context must be the same as the one passed in", context, ca.getContext());

        // The handler should also be a LifeCycle (most Logback components are)
        assertTrue("handler should implement LifeCycle",
                handler instanceof ch.qos.logback.core.spi.LifeCycle);
    }
}
