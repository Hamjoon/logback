package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringToObjectConverter_followsTheValueOfConvention_4_SBTest {

    // Helper classes for the tests
    public static class WithStaticValueOf {
        public static WithStaticValueOf valueOf(String s) {
            return new WithStaticValueOf();
        }
    }

    public static class WithNonStaticValueOf {
        public WithNonStaticValueOf valueOf(String s) {
            return this;
        }
    }

    public static class WithWrongSignature {
        public static WithWrongSignature valueOf(Integer i) {
            return new WithWrongSignature();
        }
    }

    public static class NoValueOf {
        // intentionally empty
    }

    @Test
    public void testFollowsTheValueOfConvention() {
        // Positive cases: a public static valueOf(String) method exists
        assertTrue("WithStaticValueOf should follow the convention",
                StringToObjectConverter.followsTheValueOfConvention(WithStaticValueOf.class));
        assertTrue("Integer (standard JDK wrapper) should follow the convention",
                StringToObjectConverter.followsTheValueOfConvention(Integer.class));
        assertTrue("Boolean (standard JDK wrapper) should follow the convention",
                StringToObjectConverter.followsTheValueOfConvention(Boolean.class));

        // Negative cases
        assertFalse("WithNonStaticValueOf has a valueOf method but it is not static",
                StringToObjectConverter.followsTheValueOfConvention(WithNonStaticValueOf.class));
        assertFalse("WithWrongSignature has a static valueOf but wrong parameter type",
                StringToObjectConverter.followsTheValueOfConvention(WithWrongSignature.class));
        assertFalse("NoValueOf has no valueOf method at all",
                StringToObjectConverter.followsTheValueOfConvention(NoValueOf.class));
        assertFalse("void.class should not follow the convention",
                StringToObjectConverter.followsTheValueOfConvention(void.class));
    }
}
