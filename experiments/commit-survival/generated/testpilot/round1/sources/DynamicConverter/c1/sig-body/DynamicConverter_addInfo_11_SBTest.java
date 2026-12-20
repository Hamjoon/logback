package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * Tests that {@link DynamicConverter#addInfo(String, Throwable)} correctly delegates to the internal
 * {@link ContextAwareBase} instance (field {@code cab}).
 */
public class DynamicConverter_addInfo_11_SBTest {

    @Test
    public void testAddInfo() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete DynamicConverter (it is abstract) and a mock
        // --------------------------------------------------------------------
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // mock the internal ContextAwareBase (named "cab" in DynamicConverter)
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // inject the mock into the private field "cab"
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // --------------------------------------------------------------------
        // Act – call addInfo with a non‑null throwable
        // --------------------------------------------------------------------
        RuntimeException ex = new RuntimeException("boom");
        converter.addInfo("first message", ex);

        // --------------------------------------------------------------------
        // Assert – verify delegation with the exact arguments
        // --------------------------------------------------------------------
        verify(mockCab, times(1)).addInfo("first message", ex);

        // --------------------------------------------------------------------
        // Act – call addInfo with a null throwable
        // --------------------------------------------------------------------
        converter.addInfo("second message", null);

        // --------------------------------------------------------------------
        // Assert – verify delegation with null throwable
        // --------------------------------------------------------------------
        verify(mockCab, times(1)).addInfo("second message", null);
    }
}
