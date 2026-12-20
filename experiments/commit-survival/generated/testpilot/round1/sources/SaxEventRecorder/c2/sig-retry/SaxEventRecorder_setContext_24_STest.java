package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link SaxEventRecorder#setContext(Context)}.
 */
public class SaxEventRecorder_setContext_24_STest {

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create a recorder with an initial (dummy) context
        Context initialContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // Act: set a new context on the recorder
        Context newContext = Mockito.mock(Context.class);
        recorder.setContext(newContext);

        // Assert 1: the recorder itself reports the new context (inherited from ContextAwareImpl)
        assertThat(recorder.getContext(), sameInstance(newContext));

        // Assert 2: the internal ContextAwareImpl (field named "cia") also holds the new context
        Field ciaField = SaxEventRecorder.class.getDeclaredField("cia");
        ciaField.setAccessible(true);
        ContextAwareImpl cia = (ContextAwareImpl) ciaField.get(recorder);
        assertNotNull("Internal ContextAwareImpl should not be null", cia);
        assertThat(cia.getContext(), sameInstance(newContext));
    }
}
