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
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapper = new PropertyWrapperForScripts();
        // Use the public API to inject the mocked containers.
        wrapper.setPropertyContainers(localContainer, contextContainer);
        // Re‑create a fresh instance for each test (the previous line only
        // demonstrates the API usage; the fresh instance will be configured
        // again inside the parameterised test).
        wrapper = new PropertyWrapperForScripts();
    }

    /* --------------------------------------------------- *
     *  Parameter source – one entry per JSON test case
     * --------------------------------------------------- */
    private static Stream<Arguments> isNullScenarios() {
        return Stream.of(// ----- original group -------------------------------------------------
        Arguments.of(new TestScenario("nonexistentKey", true, true, false, false, null, null, "No containers set and key does not exist → lookup returns null")), Arguments.of(new TestScenario("existingKey", false, true, true, false, "localVal", null, "Local container defines the key with a non‑null value")), Arguments.of(new TestScenario("contextOnlyKey", false, true, false, true, "ctxVal", null, "Local is null, context container provides a non‑null value")), Arguments.of(new TestScenario("duplicateKey", false, true, true, true, "localVal", null, "Both containers define the key; local value wins")), Arguments.of(new TestScenario(null, true, true, false, false, null, null, "Key argument itself is null → lookup returns null")), // ----- additional group ------------------------------------------------
        Arguments.of(new TestScenario("nullInBothContainers", true, true, true, true, null, null, "Both containers define the key with null values → lookup returns null")), Arguments.of(new TestScenario("nullInLocalNonNullInContext", false, true, true, true, "ctxVal", null, "Local null, context non‑null → lookup returns the context value")), Arguments.of(new TestScenario("nonNullInLocalNullInContext", false, true, true, true, "localVal", null, "Local non‑null, context null → lookup returns the local value")), Arguments.of(new TestScenario("", true, true, false, false, null, null, "Empty string key with no containers → lookup returns null")), // system‑property based cases (real OptionHelper call)
        Arguments.of(new TestScenario("emptySystemKey", false, false, false, false, null, "", "System property exists with empty string → isNull should be false")), Arguments.of(new TestScenario("sysOnlyKey", false, false, false, false, null, "sysVal", "System property defined with non‑empty value → isNull should be false")), Arguments.of(new TestScenario("sysOnlyKeyMissing", true, false, false, false, null, null, "System property missing and no containers → lookup returns null")), // key null after containers have been set
        Arguments.of(new TestScenario(null, true, true, true, true, null, null, "Key is null even though containers are set → lookup returns null")));
    }

    @Test
    void whenPropertyLookupReturnsNull_isNullReturnsTrue() {
        // GIVEN
        String key = "some.key";
        try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
            mockedHelper.when(() -> OptionHelper.propertyLookup(key, localContainer, contextContainer)).thenReturn(null);
            // WHEN
            boolean result = wrapper.isNull(key);
            // THEN
            assertTrue(result, "isNull should return true when the looked‑up value is null");
        }
    }

    @Test
    void whenPropertyLookupReturnsNonNull_isNullReturnsFalse() {
        // GIVEN
        String key = "another.key";
        String dummyValue = "value";
        try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
            mockedHelper.when(() -> OptionHelper.propertyLookup(key, localContainer, contextContainer)).thenReturn(dummyValue);
            // WHEN
            boolean result = wrapper.isNull(key);
            // THEN
            assertFalse(result, "isNull should return false when the looked‑up value is not null");
        }
    }

    /**
     * Executes the {@link PropertyWrapperForScripts#isNull(String)} method for every scenario defined in
     * {@link #isNullScenarios()}.
     */
    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("isNullScenarios")
    void testIsNull(TestScenario scenario) {
        // --------------------------------------------------------------------- //
        // 1️⃣  Configure the containers according to the scenario
        // --------------------------------------------------------------------- //
        PropertyContainer local = Boolean.TRUE.equals(scenario.setLocal) ? localContainer : null;
        PropertyContainer context = Boolean.TRUE.equals(scenario.setContext) ? contextContainer : null;
        wrapper.setPropertyContainers(local, context);
        // --------------------------------------------------------------------- //
        // 2️⃣  Set a system property if the scenario requires it
        // --------------------------------------------------------------------- //
        if (scenario.key != null && scenario.sysPropValue != null) {
            System.setProperty(scenario.key, scenario.sysPropValue);
        }
        try {
            // ----------------------------------------------------------------- //
            // 3️⃣  Either mock the static lookup or let the real method run
            // ----------------------------------------------------------------- //
            if (scenario.mockEnabled) {
                try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
                    mockedHelper.when(() -> OptionHelper.propertyLookup(scenario.key, local, context)).thenReturn(scenario.mockReturn);
                    boolean result = wrapper.isNull(scenario.key);
                    assertEquals(scenario.expected, result, scenario.description);
                }
            } else {
                // No mocking – we rely on the real OptionHelper implementation
                boolean result = wrapper.isNull(scenario.key);
                assertEquals(scenario.expected, result, scenario.description);
            }
        } finally {
            // ----------------------------------------------------------------- //
            // 4️⃣  Clean up any system property we may have set
            // ----------------------------------------------------------------- //
            if (scenario.key != null && scenario.sysPropValue != null) {
                System.clearProperty(scenario.key);
            }
        }
    }
}
