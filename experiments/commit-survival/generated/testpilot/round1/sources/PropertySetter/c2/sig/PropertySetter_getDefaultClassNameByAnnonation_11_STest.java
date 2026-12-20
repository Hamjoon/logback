package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertySetter_getDefaultClassNameByAnnonation_11_STest {

    /**
     * Dummy bean used only for the purpose of this test. The {@code setBar}
     * method is annotated with {@link DefaultClass} whose value points to
     * {@link java.lang.Integer}. The {@code PropertySetter#getDefaultClassNameByAnnonation}
     * method should read this annotation and return the corresponding {@link Class}
     * object.
     */
    public static class DummyBean {
        @DefaultClass("java.lang.Integer")
        public void setBar(String value) {
            // no‑op – the method body is irrelevant for the test
        }
    }

    @Test
    public void testGetDefaultClassNameByAnnonation() throws Exception {
        // Obtain the method that carries the @DefaultClass annotation
        Method method = DummyBean.class.getMethod("setBar", String.class);

        // The property name is irrelevant for the current implementation – we can
        // pass any non‑null string. Using the actual property name makes the test
        // clearer.
        String propertyName = "bar";

        // Invoke the method under test
        Class<?> result = PropertySetter.getDefaultClassNameByAnnonation(propertyName, method);

        // Verify that the returned class matches the class name supplied in the annotation
        assertThat("The class returned by getDefaultClassNameByAnnonation should be Integer.class",
                result, is(Integer.class));
    }
}
