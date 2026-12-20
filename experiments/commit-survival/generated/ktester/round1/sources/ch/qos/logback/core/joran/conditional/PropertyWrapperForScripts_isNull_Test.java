package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

class PropertyWrapperForScripts_isNull_Test {

    /**
     * Instance of the class under test.
     */
    private PropertyWrapperForScripts wrapper;

    //     @Mock
    private PropertyContainer localContainer;

    //     @Mock
    private PropertyContainer contextContainer;

    private PropertyContainer local;

    private PropertyContainer context;

    /**
     * Unit tests for {@link PropertyWrapperForScripts#isNull(String)}.
     */
    @ExtendWith(MockitoExtension.class)
    class PropertyWrapperForScriptsIsNullTest {

        /**
         * Instance of the class under test.
         */
        private PropertyWrapperForScripts wrapper;

        /**
         * Mocked containers that will be supplied to the wrapper.
         */
        @Mock
        private PropertyContainer localContainer;

        @Mock
        private PropertyContainer contextContainer;

        /**
         * Simple data holder used by the parameterised test.
         */
        private static final class TestScenario {

            final String key;

            final boolean mockEnabled;

            final Boolean setLocal;

            final Boolean setContext;

            final boolean expected;

            final String mockReturn;

            final String sysPropValue;

            final String description;

            TestScenario(String key, boolean mockEnabled, Boolean setLocal, Boolean setContext, boolean expected, String mockReturn, String sysPropValue, String description) {
                this.key = key;
                this.mockEnabled = mockEnabled;
                this.setLocal = setLocal;
                this.setContext = setContext;
                this.expected = expected;
                this.mockReturn = mockReturn;
                this.sysPropValue = sysPropValue;
                this.description = description;
            }

            @Override
            public String toString() {
                return description;
            }
        }

        @BeforeEach
        void setup() {
            wrapper = new PropertyWrapperForScripts();
        }

        /* --------------------------------------------------- *
     *  Parameter source – one entry per JSON test case
     * --------------------------------------------------- */
        private static Stream<Arguments> isNullScenarios() {
            return Stream.of(// mockEnabled = true → we mock OptionHelper.propertyLookup
            Arguments.of(new TestScenario("nonexistentKey", true, true, false, true, null, null, "No containers set and key does not exist → lookup returns null")), Arguments.of(new TestScenario("existingKey", false, true, true, false, "localVal", null, "Local container defines the key with a non‑null value")), Arguments.of(new TestScenario("contextOnlyKey", false, true, false, true, "ctxVal", null, "Local is null, context container provides a non‑null value")), Arguments.of(new TestScenario("duplicateKey", false, true, true, true, "localVal", null, "Both containers define the key; local value wins")), Arguments.of(new TestScenario(null, true, true, false, true, null, null, "Key argument itself is null → lookup returns null")), // system‑property based cases (real OptionHelper call)
            Arguments.of(new TestScenario("nullInBothContainers", true, true, true, true, null, null, "Both containers define the key with null values → lookup returns null")), Arguments.of(new TestScenario("nullInLocalNonNullInContext", false, true, true, true, "ctxVal", null, "Local null, context non‑null → lookup returns the context value")), Arguments.of(new TestScenario("nonNullInLocalNullInContext", false, true, true, true, "localVal", null, "Local non‑null, context null → lookup returns the local value")), Arguments.of(new TestScenario("", true, true, false, true, null, null, "Empty string key with no containers → lookup returns null")), Arguments.of(new TestScenario("emptySystemKey", false, false, false, false, null, "", "System property exists with empty string → isNull should be false")), Arguments.of(new TestScenario("sysOnlyKey", false, false, false, false, null, "sysVal", "System property defined with non‑empty value → isNull should be false")), Arguments.of(new TestScenario("sysOnlyKeyMissing", true, false, false, true, null, null, "System property missing and no containers → lookup returns null")), Arguments.of(new TestScenario(null, true, true, true, true, null, null, "Key is null even though containers are set → lookup returns null")));
        }

        @Test
        void whenPropertyLookupReturnsNull_isNullReturnsTrue() {
            String key = "some.key";
            try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
                mockedHelper.when(() -> OptionHelper.propertyLookup(key, localContainer, contextContainer)).thenReturn(null);
                wrapper.setPropertyContainers(localContainer, contextContainer);
                boolean result = wrapper.isNull(key);
                assertTrue(result, "isNull should return true when the looked‑up value is null");
            }
        }

        @Test
        void whenPropertyLookupReturnsNonNull_isNullReturnsFalse() {
            String key = "another.key";
            String dummyValue = "value";
            try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
                mockedHelper.when(() -> OptionHelper.propertyLookup(key, localContainer, contextContainer)).thenReturn(dummyValue);
                wrapper.setPropertyContainers(localContainer, contextContainer);
                boolean result = wrapper.isNull(key);
                assertFalse(result, "isNull should return false when the looked‑up value is not null");
            }
        }

        @ParameterizedTest(name = "{index}: {0.description}")
        @MethodSource("isNullScenarios")
        void testIsNull(TestScenario scenario) {
            // 1️⃣  Configure the containers according to the scenario
            PropertyContainer local = Boolean.TRUE.equals(scenario.setLocal) ? localContainer : null;
            PropertyContainer context = Boolean.TRUE.equals(scenario.setContext) ? contextContainer : null;
            wrapper.setPropertyContainers(local, context);
            // 2️⃣  Set a system property if the scenario requires it
            if (scenario.key != null && scenario.sysPropValue != null) {
                System.setProperty(scenario.key, scenario.sysPropValue);
            }
            try {
                // 3️⃣  Either mock the static lookup or let the real method run
                if (scenario.mockEnabled) {
                    try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
                        mockedHelper.when(() -> OptionHelper.propertyLookup(scenario.key, local, context)).thenReturn(scenario.mockReturn);
                        boolean result = wrapper.isNull(scenario.key);
                        assertEquals(scenario.expected, result, scenario.description);
                    }
                } else {
                    // No mocking – rely on the real OptionHelper implementation
                    boolean result = wrapper.isNull(scenario.key);
                    assertEquals(scenario.expected, result, scenario.description);
                }
            } finally {
                // 4️⃣  Clean up any system property we may have set
                if (scenario.key != null && scenario.sysPropValue != null) {
                    System.clearProperty(scenario.key);
                }
            }
        }
    }

    /**
     * Simple data holder used by the parameterised test.
     */
    private static final class TestScenario {

        final String key;

        final boolean mockEnabled;

        final Boolean setLocal;

        final Boolean setContext;

        final boolean expected;

        final String mockReturn;

        final String sysPropValue;

        final String description;

        TestScenario(String key, boolean mockEnabled, Boolean setLocal, Boolean setContext, boolean expected, String mockReturn, String sysPropValue, String description) {
            this.key = key;
            this.mockEnabled = mockEnabled;
            this.setLocal = setLocal;
            this.setContext = setContext;
            this.expected = expected;
            this.mockReturn = mockReturn;
            this.sysPropValue = sysPropValue;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Simple data holder used by the parameterised test.
     */
//     private static final class TestScenario {

        final String key;

        final boolean mockEnabled;

        final Boolean setLocal;

        final Boolean setContext;

        final boolean expected;

        final String mockReturn;

        final String sysPropValue;

        final String description;

        TestScenario(String key, boolean mockEnabled, Boolean setLocal, Boolean setContext, boolean expected, String mockReturn, String sysPropValue, String description) {
            this.key = key;
            this.mockEnabled = mockEnabled;
            this.setLocal = setLocal;
            this.setContext = setContext;
            this.expected = expected;
            this.mockReturn = mockReturn;
            this.sysPropValue = sysPropValue;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        wrapper = new PropertyWrapperForScripts();
        // Use the public API to inject the mocked containers.
        wrapper.setPropertyContainers(localContainer, contextContainer);
        // Re‑create a fresh instance for each test (the previous line only
        // demonstrates the API usage; the fresh instance will be configured
        // again inside the parameterised test).
        wrapper = new PropertyWrapperForScripts();
    }

    /**
     * Set the containers that will be consulted during property lookup.
     *
     * @param local   the local container (may be {@code null})
     * @param context the context container (may be {@code null})
     */
    public void setPropertyContainers(PropertyContainer local, PropertyContainer context) {
        this.local = local;
        this.context = context;
    }

    /**
     * Returns {@code true} if the property identified by {@code key} resolves
     * to {@code null}.  If {@code key} itself is {@code null} the method also
     * returns {@code true}.
     *
     * @param key the property key
     * @return {@code true} when the looked‑up value is {@code null}
     */
    public boolean isNull(String key) {
        // A null key cannot be looked up – treat it as “null”.
        if (key == null) {
            return true;
        }
        // OptionHelper.propertyLookup returns the value or null.
        Object value = OptionHelper.propertyLookup(key, local, context);
        return value == null;
    }
}