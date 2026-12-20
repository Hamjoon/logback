package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_instantiateByClassNameAndParameter_4_STest {

    // Simple hierarchy used for the test
    public static class Base {
    }

    public static class TestImpl extends Base {
        private final String param;

        public TestImpl(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // --------------------------------------------------------------------
        // Positive path: correct class name, super class and constructor param
        // --------------------------------------------------------------------
        Object obj = OptionHelper.instantiateByClassNameAndParameter(
                TestImpl.class.getName(),
                Base.class,
                this.getClass().getClassLoader(),
                String.class,
                "expectedValue");

        // Verify the returned object is of the expected type and holds the right value
        assertThat(obj, instanceOf(TestImpl.class));
        TestImpl impl = (TestImpl) obj;
        assertEquals("expectedValue", impl.getParam());

        // --------------------------------------------------------------------
        // Negative path: request a super class that the target does NOT extend
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    TestImpl.class.getName(),
                    java.util.List.class, // unrelated super class
                    this.getClass().getClassLoader(),
                    String.class,
                    "ignored");
            fail("Expected IncompatibleClassException was not thrown");
        } catch (IncompatibleClassException e) {
            // expected – verify the message mentions the super class name
            assertThat(e.getMessage(), containsString("java.util.List"));
        }

        // --------------------------------------------------------------------
        // Negative path: request a constructor parameter type that does not match
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassNameAndParameter(
                    TestImpl.class.getName(),
                    Base.class,
                    this.getClass().getClassLoader(),
                    Integer.class, // wrong parameter type
                    123);
            fail("Expected DynamicClassLoadingException was not thrown");
        } catch (DynamicClassLoadingException e) {
            // expected – verify the message mentions the missing constructor
            assertThat(e.getMessage(), containsString("Integer"));
        }
    }
}
