package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code transform(E, String)} method of
 * {@link ReplacingCompositeConverter}. The test creates a concrete subclass
 * that exposes the method, configures it with a regex/replacement pair,
 * and verifies both the replacement behaviour and the fallback when the
 * converter is not properly initialised.
 */
public class ReplacingCompositeConverter_transform_2_STest {

    @Test
    public void testTransform() {
        // Concrete subclass that simply forwards the protected transform method.
        class TestConverter extends ReplacingCompositeConverter<Object> {
            @Override
            protected String write(Object event) {
                // Not used in this test.
                return "";
            }

            /** Exposes the protected {@code transform} for testing. */
            public String exposeTransform(Object event, String in) {
                return super.transform(event, in);
            }
        }

        // -----------------------------------------------------------------
        // 1. Normal operation: pattern and replacement are supplied.
        // -----------------------------------------------------------------
        TestConverter converter = new TestConverter();
        // configure with regex "foo" and replacement "bar"
        converter.setOptionList(Arrays.asList("foo", "bar"));
        converter.start(); // initialises the internal Pattern and replacement

        String transformed = converter.exposeTransform(null, "foo123foo");
        assertEquals("bar123bar", transformed);

        // -----------------------------------------------------------------
        // 2. Fallback behaviour: insufficient options -> pattern stays null.
        // -----------------------------------------------------------------
        TestConverter broken = new TestConverter();
        // supply only one option; start() will not initialise pattern/replacement
        broken.setOptionList(Collections.singletonList("onlyOneOption"));
        broken.start(); // pattern == null, replacement == null

        String unchanged = broken.exposeTransform(null, "noChange");
        assertEquals("noChange", unchanged);
    }
}
