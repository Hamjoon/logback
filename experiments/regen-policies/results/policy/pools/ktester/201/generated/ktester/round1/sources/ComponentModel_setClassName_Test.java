package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ComponentModel_setClassName_Test {

    @Test
    @DisplayName("setClassName stores the provided non‑null class name")
    void setClassName_assignsNonNullValue() {
        // given
        ComponentModel model = new ComponentModel();
        String expectedClassName = "com.example.MyClass";
        // when
        model.setClassName(expectedClassName);
        // then
        assertEquals(expectedClassName, model.getClassName(), "The className field should contain the value passed to setClassName");
    }

    @Test
    @DisplayName("setClassName stores null when null is supplied")
    void setClassName_assignsNullValue() {
        // given
        ComponentModel model = new ComponentModel();
        // when
        model.setClassName(null);
        // then
        assertNull(model.getClassName(), "The className field should be null after setting a null value");
    }

    @ParameterizedTest(name = "setClassName with value \"{0}\"")
    @ValueSource(strings = { // empty string
    "", // single space
    " ", // whitespace characters
    "\t\n", // inner class notation
    "com.example.Foo$Bar", // Unicode character
    "org.example.ßpecial", // typical fully‑qualified name
    "java.util.ArrayList" })
    @DisplayName("setClassName correctly stores various non‑null strings")
    void setClassName_storesVariousStrings(String input) {
        // given
        ComponentModel model = new ComponentModel();
        // when
        model.setClassName(input);
        // then
        assertEquals(input, model.getClassName(), () -> "Expected className to be stored as \"" + input + "\"");
    }

    @Test
    @DisplayName("toString reflects the current className after setClassName")
    void toString_includesClassName() {
        // given
        ComponentModel model = new ComponentModel();
        String className = "com.example.Service";
        model.setClassName(className);
        // when
        String description = model.toString();
        // then
        assertNotNull(description, "toString() should never return null");
        assertTrue(description.contains(className), "toString() output should contain the className that was set");
    }
}
