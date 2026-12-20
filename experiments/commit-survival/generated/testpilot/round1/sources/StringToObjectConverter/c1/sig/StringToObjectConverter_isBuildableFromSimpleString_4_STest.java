package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware – the converter only needs it for logging.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // 1. Primitive wrapper – Integer should be buildable.
        StringToObjectConverter intConverter = new StringToObjectConverter(Integer.class, mockContext);
        assertThat("Integer should be buildable from a simple string", intConverter.isBuildableFromSimpleString(),
                Matchers.is(true));

        // 2. Enum – SampleEnum should be buildable.
        StringToObjectConverter enumConverter = new StringToObjectConverter(SampleEnum.class, mockContext);
        assertThat("Enum should be buildable from a simple string", enumConverter.isBuildableFromSimpleString(),
                Matchers.is(true));

        // 3. Class with a public String constructor – e.g., java.util.Date has a String ctor (deprecated)
        //    but Logback treats Date as not buildable from a simple string because it expects a pattern.
        StringToObjectConverter dateConverter = new StringToObjectConverter(Date.class, mockContext);
        assertThat("Date should NOT be buildable from a simple string", dateConverter.isBuildableFromSimpleString(),
                Matchers.is(false));

        // 4. Custom class without a String constructor – should be false.
        StringToObjectConverter customConverter = new StringToObjectConverter(NoStringCtor.class, mockContext);
        assertThat("Class without String ctor should NOT be buildable from a simple string",
                customConverter.isBuildableFromSimpleString(), Matchers.is(false));
    }
}
