package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_isNull_Test {

    private PropertyWrapperForScripts wrapper;

    @Mock
    private PropertyContainer local;

    @Mock
    private PropertyContainer context;

    @BeforeEach
    void setupBeforeEach() {
        wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        wrapper = new PropertyWrapperForScripts();
        // By default both containers are non‑null mocks.
        wrapper.setPropertyContainers(local, context);
    }

    private static Stream<Arguments> provideNotDefinedCases() {
        return Stream.of(Arguments.of("unknown.property", true, "When the key does not exist in either the local or the context PropertyContainer, OptionHelper.propertyLookup returns null, therefore isNull should return true."), Arguments.of("missing", true, "Even if both PropertyContainers are explicitly set to null, a lookup for any key yields null, so isNull must return true."));
    }

    @Test
    void isNull_returnsTrueWhenPropertyLookupReturnsNull() {
        // given
        String key = "some.key";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(null);
            // when
            boolean result = wrapper.isNull(key);
            // then
            assertTrue(result, "isNull should return true when the looked‑up value is null");
            mocked.verify(() -> OptionHelper.propertyLookup(key, local, context));
        }
    }

    @Test
    void isNull_returnsFalseWhenPropertyLookupReturnsNonNull() {
        // given
        String key = "another.key";
        String value = "someValue";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, local, context)).thenReturn(value);
            // when
            boolean result = wrapper.isNull(key);
            // then
            assertFalse(result, "isNull should return false when the looked‑up value is not null");
            mocked.verify(() -> OptionHelper.propertyLookup(key, local, context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 1 – property not defined in any container
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("provideNotDefinedCases")
    void isNull_propertyNotDefined(String key, boolean expected, String description) {
        // For the "missing" case both containers must be null.
        if ("missing".equals(key)) {
            wrapper.setPropertyContainers(null, null);
        }
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn(// lookup yields null → isNull should be true
            null);
            boolean result = wrapper.isNull(key);
            assertEquals(expected, result, description);
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 2 – property defined in local container
     * ------------------------------------------------------------- */
    @Test
    void isNull_propertyDefinedInLocal() {
        String key = "local.prop";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn("valueFromLocal");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "The key exists in the local PropertyContainer, so isNull must return false.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 3 – property defined only in context container
     * ------------------------------------------------------------- */
    @Test
    void isNull_propertyDefinedOnlyInContext() {
        String key = "context.prop";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn("valueFromContext");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "The key exists only in the context container, so isNull must return false.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 4 – null key argument
     * ------------------------------------------------------------- */
    @Test
    void isNull_nullKeyArgument() {
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(null, wrapper.local, wrapper.context)).thenReturn(null);
            boolean result = wrapper.isNull(null);
            assertTrue(result, "A null key should lead to a null lookup result, therefore isNull must return true.");
            mocked.verify(() -> OptionHelper.propertyLookup(null, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 5 – empty string key
     * ------------------------------------------------------------- */
    @Test
    void isNull_emptyStringKey() {
        String key = "";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn(null);
            boolean result = wrapper.isNull(key);
            assertTrue(result, "An empty string is not a valid property name; lookup yields null, so isNull must be true.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 6 – property defined in both containers (local precedence)
     * ------------------------------------------------------------- */
    @Test
    void isNull_propertyDefinedInBothContainers_LocalPrecedence() {
        String key = "shared.prop";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            // Simulate OptionHelper returning the local value first.
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn("localValue");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "Local container overrides context; a non‑null value means isNull must be false.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 7 – property defined in local container when context is null
     * ------------------------------------------------------------- */
    @Test
    void isNull_localDefined_ContextNull() {
        String key = "local.only";
        // context is null
        wrapper.setPropertyContainers(local, null);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn("valueFromLocal");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "Lookup finds the local value even though context is null.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 8 – property defined in context container when local is null
     * ------------------------------------------------------------- */
    @Test
    void isNull_contextDefined_LocalNull() {
        String key = "context.only";
        // local is null
        wrapper.setPropertyContainers(null, context);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn("valueFromContext");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "Lookup falls back to the context container when local is null.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 9 – property value is empty string
     * ------------------------------------------------------------- */
    @Test
    void isNull_propertyValueEmptyString() {
        String key = "empty.value";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn(// empty but non‑null
            "");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "An empty string is a valid (non‑null) value, so isNull must be false.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 10 – property value is whitespace only
     * ------------------------------------------------------------- */
    @Test
    void isNull_propertyValueWhitespaceOnly() {
        String key = "blank.value";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn(// whitespace but non‑null
            "   ");
            boolean result = wrapper.isNull(key);
            assertFalse(result, "Whitespace‑only value is non‑null; isNull must return false.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 11 – key with surrounding whitespace
     * ------------------------------------------------------------- */
    @Test
    void isNull_keyWithSurroundingWhitespace() {
        String key = "  spaced.key  ";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn(null);
            boolean result = wrapper.isNull(key);
            assertTrue(result, "Key with leading/trailing spaces does not match any property, lookup returns null.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 12 – key matches a system property
     * ------------------------------------------------------------- */
    @Test
    void isNull_keyMatchesSystemProperty() {
        String key = "java.version";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenReturn(// non‑null on a normal JVM
            System.getProperty(key));
            boolean result = wrapper.isNull(key);
            assertFalse(result, "System property exists; isNull must return false.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }

    /* -------------------------------------------------------------
     *  Group 13 – SecurityException when system property access denied
     * ------------------------------------------------------------- */
    @Test
    void isNull_securityExceptionFromSystemProperty() {
        String key = "java.home";
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context)).thenThrow(SecurityException.class);
            assertThrows(SecurityException.class, () -> wrapper.isNull(key), "SecurityException should propagate when system property access is denied.");
            mocked.verify(() -> OptionHelper.propertyLookup(key, wrapper.local, wrapper.context));
        }
    }
}
