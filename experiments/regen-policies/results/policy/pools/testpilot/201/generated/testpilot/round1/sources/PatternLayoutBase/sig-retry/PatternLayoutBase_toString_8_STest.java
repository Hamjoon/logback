package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_toString_8_STest {

    /**
     * Verifies that {@link PatternLayoutBase#toString()} returns a string that
     * contains the concrete class name and the current pattern (including the
     * {@code null} case). The test uses an anonymous concrete subclass that
     * supplies the minimal required abstract method implementations.
     */
    @Test
    public void testToString() {
        // ----- concrete subclass of the abstract PatternLayoutBase -----
        PatternLayoutBase<Object> layoutWithPattern = new PatternLayoutBase<Object>() {
            private static final long serialVersionUID = 1L;

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No converters needed for this test
                return Collections.emptyMap();
            }

            @Override
            public Map<String, Class<? extends Converter<Object>>> getEffectiveConverterMap() {
                // No converters needed for this test
                return Collections.emptyMap();
            }

            @Override
            public Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // No converters needed for this test
                return Collections.emptyMap();
            }
        };

        // set a non‑null pattern and verify the string representation
        layoutWithPattern.setPattern("%msg");
        String expectedWithPattern = layoutWithPattern.getClass().getSimpleName()
                + "(pattern=%msg)";
        assertEquals("toString() should include the concrete class name and the pattern",
                expectedWithPattern, layoutWithPattern.toString());

        // ----- another instance without setting a pattern (null) -----
        PatternLayoutBase<Object> layoutWithNullPattern = new PatternLayoutBase<Object>() {
            private static final long serialVersionUID = 1L;

            @Override
            public Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }

            @Override
            public Map<String, Class<? extends Converter<Object>>> getEffectiveConverterMap() {
                return Collections.emptyMap();
            }

            @Override
            public Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                return Collections.emptyMap();
            }
        };

        // pattern is null by default
        String expectedWithNull = layoutWithNullPattern.getClass().getSimpleName()
                + "(pattern=null)";
        assertEquals("toString() should correctly represent a null pattern",
                expectedWithNull, layoutWithNullPattern.toString());
    }
}
