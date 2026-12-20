package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#register(LifeCycle)}.
 */
public class ContextBase_register_22_STest {

    @Test
    public void testRegister() {
        // Arrange: create a fresh context and a mock LifeCycle component
        ContextBase context = new ContextBase();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component with the context
        context.register(component);

        // Assert 1: the component should have been given the context
        Mockito.verify(component).setContext(context);

        // Assert 2: registration must not start or stop the component immediately
        Mockito.verify(component, Mockito.never()).start();
        Mockito.verify(component, Mockito.never()).stop();

        // Act 2: stop the context – this should propagate the stop call to the component
        context.stop();

        // Assert 3: the component's stop method must be invoked when the context stops
        Mockito.verify(component).stop();
    }
}
