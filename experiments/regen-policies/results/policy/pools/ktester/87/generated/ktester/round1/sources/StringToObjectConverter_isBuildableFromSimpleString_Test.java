package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_isBuildableFromSimpleString_Test {

    private StringToObjectConverter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new StringToObjectConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference.
        converter = null;
    }

    @Test
    void shouldReturnFalseWhenIsBuildableFromSimpleStringIsInvoked() {
        // given – the converter instance is already created in @BeforeEach
        // when
        boolean result = converter.isBuildableFromSimpleString();
        // then
        assertFalse(result, "isBuildableFromSimpleString() should return false by default");
    }

    /**
     * Invoke the package‑private method via reflection and confirm that it still
     * returns {@code false}. This guards against accidental changes that rely on
     * the caller's access level.
     */
    @Test
    void shouldReturnFalseWhenInvokedViaReflection() throws Exception {
        // Obtain the method object for the package‑private method.
        Method method = StringToObjectConverter.class.getDeclaredMethod("isBuildableFromSimpleString");
        // Make it accessible despite its default (package‑private) visibility.
        method.setAccessible(true);
        // Invoke the method on the test instance.
        Object rawResult = method.invoke(converter);
        // The method returns a primitive boolean, which is auto‑boxed to Boolean.
        assertTrue(rawResult instanceof Boolean, "Reflection invocation should yield a Boolean instance");
        boolean result = (Boolean) rawResult;
        // Verify the constant return value.
        assertFalse(result, "Reflectively invoked isBuildableFromSimpleString() should return false");
    }
}
