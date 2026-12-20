package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;

public class DynamicConverter_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * invoke {@link DynamicConverter#start()} and inspect its side‑effects.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange – create a converter, give it a mock Context and a single option.
        TestDynamicConverter converter = new TestDynamicConverter();

        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);
        // The option that DynamicConverter should treat as its pattern.
        String expectedPattern = "%msg";
        converter.setOptionList(Collections.singletonList(expectedPattern));

        // Act – start the converter.
        converter.start();

        // Assert – the converter must be marked as started.
        assertTrue("Converter should be started", ((LifeCycle) converter).isStarted());

        // Use reflection to verify that the private 'pattern' field was set correctly.
        Field patternField = DynamicConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Object actualPattern = patternField.get(converter);
        assertEquals("Pattern field should contain the supplied option", expectedPattern, actualPattern);

        // Verify that a PatternLayout (or equivalent) was created and started.
        // The field name in the actual Logback source is 'patternLayout'.
        Field layoutField = DynamicConverter.class.getDeclaredField("patternLayout");
        layoutField.setAccessible(true);
        Object layoutObj = layoutField.get(converter);
        assertNotNull("PatternLayout should have been instantiated", layoutObj);

        // The layout implements LifeCycle; ensure it is started.
        assertTrue("PatternLayout should be started",
                ((LifeCycle) layoutObj).isStarted());
    }
}
