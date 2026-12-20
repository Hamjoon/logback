package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link DynamicConverter#setOptionList(java.util.List)}.
 */
public class DynamicConverter_setOptionList_4_SBTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it for testing. The {@code convert} method is irrelevant for this
     * test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testSetOptionList() {
        // Create a concrete converter instance.
        DynamicConverter<Object> converter = new TestConverter();

        // Prepare a non‑empty option list.
        List<String> optionList = new ArrayList<>();
        optionList.add("first");
        optionList.add("second");

        // Set the option list and verify that the internal field references the same object.
        converter.setOptionList(optionList);
        try {
            Field field = DynamicConverter.class.getDeclaredField("optionList");
            field.setAccessible(true);
            Object stored = field.get(converter);
            assertSame("The stored option list should be the same instance that was set", optionList, stored);
        } catch (Exception e) {
            fail("Reflection failed while checking optionList: " + e);
        }

        // Now set the option list to null and verify that the internal field becomes null.
        converter.setOptionList(null);
        try {
            Field field = DynamicConverter.class.getDeclaredField("optionList");
            field.setAccessible(true);
            Object stored = field.get(converter);
            assertNull("The stored option list should be null after setting null", stored);
        } catch (Exception e) {
            fail("Reflection failed while checking optionList after null assignment: " + e);
        }
    }
}
