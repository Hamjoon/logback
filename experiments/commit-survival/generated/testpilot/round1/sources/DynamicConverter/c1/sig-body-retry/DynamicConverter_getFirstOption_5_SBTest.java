package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DynamicConverter#getFirstOption()}.
 */
public class DynamicConverter_getFirstOption_5_SBTest {

    /**
     * A minimal concrete subclass of {@link DynamicConverter} so that we can
     * instantiate it and manipulate the protected {@code optionList} field.
     *
     * @param <E> the type parameter required by {@code DynamicConverter}
     */
    private static class TestDynamicConverter<E> extends DynamicConverter<E> {
        /**
         * The {@link DynamicConverter} class is abstract and requires an
         * implementation of {@link #convert(Object)}. For the purpose of this
         * test the conversion result is irrelevant, so we simply return {@code null}.
         */
        @Override
        public String convert(E event) {
            return null;
        }
    }

    @Test
    public void testGetFirstOption() throws Exception {
        TestDynamicConverter<Object> converter = new TestDynamicConverter<>();

        // Access the protected field "optionList" declared in the superclass hierarchy.
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);

        // 1. optionList == null  →  getFirstOption() should return null
        optionListField.set(converter, null);
        assertNull("When optionList is null, getFirstOption() must return null",
                converter.getFirstOption());

        // 2. optionList is an empty list  →  getFirstOption() should return null
        optionListField.set(converter, Collections.emptyList());
        assertNull("When optionList is empty, getFirstOption() must return null",
                converter.getFirstOption());

        // 3. optionList contains elements  →  getFirstOption() should return the first element
        List<String> list = new ArrayList<>();
        list.add("first");
        list.add("second");
        optionListField.set(converter, list);
        assertEquals("When optionList has elements, getFirstOption() must return the first one",
                "first", converter.getFirstOption());
    }
}
