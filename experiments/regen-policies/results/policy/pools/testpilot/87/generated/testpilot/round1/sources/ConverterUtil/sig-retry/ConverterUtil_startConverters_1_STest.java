package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.InOrder;
import org.mockito.MockSettings;
import org.mockito.MockitoAnnotations;

/**
 * Fixed test for {@link ConverterUtil#startConverters(Converter)}.
 *
 * The original test failed because {@link Converter} is an interface that does not
 * declare a {@code start()} method. The {@code start()} method is defined in the
 * {@link LifeCycle} interface, which concrete converter implementations also implement.
 * To verify that {@code start()} is invoked we create mocks of {@link Converter}
 * that also implement {@link LifeCycle} using Mockito's {@code extraInterfaces}
 * feature and verify the {@code start()} calls on the {@link LifeCycle} view.
 */
public class ConverterUtil_startConverters_1_STest {

    @Test
    public void testStartConverters() {
        // Create a chain of three mock converters that also implement LifeCycle
        MockSettings lifeCycleSettings = Mockito.withSettings().extraInterfaces(LifeCycle.class);
        Converter<Object> c1 = Mockito.mock(Converter.class, lifeCycleSettings);
        Converter<Object> c2 = Mockito.mock(Converter.class, lifeCycleSettings);
        Converter<Object> c3 = Mockito.mock(Converter.class, lifeCycleSettings);

        // Stub the linked‑list navigation used by startConverters
        Mockito.when(c1.getNext()).thenReturn(c2);
        Mockito.when(c2.getNext()).thenReturn(c3);
        Mockito.when(c3.getNext()).thenReturn(null);

        // Call the method under test
        ConverterUtil.startConverters(c1);

        // Verify that start() was invoked on each converter, in order
        InOrder inOrder = Mockito.inOrder(c1, c2, c3);
        inOrder.verify((LifeCycle) c1).start();
        inOrder.verify((LifeCycle) c2).start();
        inOrder.verify((LifeCycle) c3).start();

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(c1, c2, c3);
    }
}
