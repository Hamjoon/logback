package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;

/**
 * Tests for {@link StringToObjectConverter#isBuildableFromSimpleString()}.
 */
public class StringToObjectConverter_isBuildableFromSimpleString_4_STest {

    // Simple enum for testing – enums are buildable from simple strings.
    private enum SampleEnum {
        ONE, TWO
    }

    // Class without a String‑argument constructor – should NOT be buildable.
    private static class NoStringCtor {
        public NoStringCtor() {}
    }

    /**
     * Helper that creates a {@link StringToObjectConverter},
     * sets the target type and returns it.
     */
    private StringToObjectConverter converterFor(Class<?> targetClass) {
        StringToObjectConverter converter = new StringToObjectConverter();
        converter.setTargetType(targetClass);
        // No need to set a context for the logic we are testing.
        return converter;
    }

    @Test
    public void testIsBuildableFromSimpleString() {
        // 1. Primitive wrapper – Integer should be buildable.
        StringToObjectConverter intConverter = converterFor(Integer.class);
        assertThat("Integer should be buildable from a simple string",
                intConverter.isBuildableFromSimpleString(),
                Matchers.is(true));

        // 2. Enum – SampleEnum should be buildable.
        StringToObjectConverter enumConverter = converterFor(SampleEnum.class);
        assertThat("Enum should be buildable from a simple string",
                enumConverter.isBuildableFromSimpleString(),
                Matchers.is(true));

        // 3. Class with a public String constructor – e.g., java.util.Date has a String ctor (deprecated)
        //    Logback treats Date as not buildable from a simple string because it expects a pattern.
        StringToObjectConverter dateConverter = converterFor(Date.class);
        assertThat("Date should NOT be buildable from a simple string",
                dateConverter.isBuildableFromSimpleString(),
                Matchers.is(false));

        // 4. Custom class without a String constructor – should be false.
        StringToObjectConverter customConverter = converterFor(NoStringCtor.class);
        assertThat("Class without String ctor should NOT be buildable from a simple string",
                customConverter.isBuildableFromSimpleString(),
                Matchers.is(false));
    }
}
