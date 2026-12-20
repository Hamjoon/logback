package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_instantiateByClassNameAndParameter_4_STest {

    /**
     * Verify that {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, ClassLoader, Class, Object)}
     * correctly loads a class, checks its type hierarchy and invokes the appropriate constructor.
     */
    @Test
    public void testInstantiateByClassNameAndParameter() throws IncompatibleClassException, DynamicClassLoadingException {
        // Arrange
        String className = SimpleStringHolder.class.getName();
        Class<?> superClass = Object.class;                     // SimpleStringHolder extends Object implicitly
        ClassLoader classLoader = this.getClass().getClassLoader();
        Class<?> paramType = String.class;
        String paramValue = "expectedValue";

        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(
                className,
                superClass,
                classLoader,
                paramType,
                paramValue
        );

        // Assert
        assertThat("Result should be an instance of SimpleStringHolder", result, instanceOf(SimpleStringHolder.class));
        SimpleStringHolder holder = (SimpleStringHolder) result;
        assertThat("Constructor argument should be stored correctly", holder.getValue(), is(paramValue));
    }

    /** Simple class used for the positive test case. */
    public static class SimpleStringHolder {
        private final String value;

        public SimpleStringHolder(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
