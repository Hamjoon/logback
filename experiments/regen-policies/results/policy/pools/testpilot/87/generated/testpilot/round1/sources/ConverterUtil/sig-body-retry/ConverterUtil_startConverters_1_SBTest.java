package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class ConverterUtil_startConverters_1_SBTest {

    @Test
    public void testStartConverters() throws Exception {
        // Mock a CompositeConverter (head of the chain)
        @SuppressWarnings("unchecked")
        CompositeConverter<String> composite = (CompositeConverter<String>) mock(CompositeConverter.class);
        // Mock its child converter (a DynamicConverter)
        @SuppressWarnings("unchecked")
        DynamicConverter<String> child = (DynamicConverter<String>) mock(DynamicConverter.class);
        // Mock the next converter in the chain (another DynamicConverter)
        @SuppressWarnings("unchecked")
        DynamicConverter<String> next = (DynamicConverter<String>) mock(DynamicConverter.class);

        // Build the linked list: composite -> next -> null
        when(composite.getNext()).thenReturn(next);
        when(next.getNext()).thenReturn(null);

        // Inject the child converter into the composite (field is protected in the real class)
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        childField.set(composite, child);

        // Invoke the method under test
        ConverterUtil.startConverters(composite);

        // Verify the start order:
        // 1. child.start() – called explicitly by ConverterUtil
        // 2. composite.start() – called by ConverterUtil
        // 3. child.start() – called again inside CompositeConverter.start()
        // 4. next.start() – called by ConverterUtil
        InOrder inOrder = inOrder(child, composite, next);
        inOrder.verify(child).start();      // explicit start
        inOrder.verify(composite).start();  // composite start
        inOrder.verify(child).start();      // start from inside CompositeConverter.start()
        inOrder.verify(next).start();       // next converter start

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(child, composite, next);
    }
}
