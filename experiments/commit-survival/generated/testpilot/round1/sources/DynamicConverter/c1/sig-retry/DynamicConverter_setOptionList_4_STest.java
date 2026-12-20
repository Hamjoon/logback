package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link DynamicConverter#setOptionList(java.util.List)}.
 */
public class DynamicConverter_setOptionList_4_STest {

    /**
     * Simple concrete subclass that implements the abstract {@code convert} method.
     * No additional behaviour is required for this test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
        // No need to expose {@code optionList}; we can use the protected
        // {@code getOptionList()} method inherited from {@link DynamicConverter}.
    }

    @Test
    public void testSetOptionList() {
        TestConverter converter = new TestConverter();

        // 1. Set a non‑null option list and verify the internal field is the same instance.
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        converter.setOptionList(opts);
        assertSame(
                "The option list should be stored as the same instance that was passed in",
                opts,
                converter.getOptionList()
        );

        // 2. Set a different list and verify the reference changes accordingly.
        List<String> otherOpts = new ArrayList<>();
        otherOpts.add("third");
        converter.setOptionList(otherOpts);
        assertSame(
                "The option list should be updated to the new instance",
                otherOpts,
                converter.getOptionList()
        );

        // 3. Set null and verify the internal field becomes null.
        converter.setOptionList(null);
        assertNull(
                "The option list should be null after setting null",
                converter.getOptionList()
        );
    }
}
