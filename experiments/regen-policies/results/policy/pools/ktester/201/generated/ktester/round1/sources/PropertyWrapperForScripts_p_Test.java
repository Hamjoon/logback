package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_p_Test {

    // Class under test
    private PropertyWrapperForScripts wrapper;

    // Mocked collaborators
    @Mock
    private PropertyContainer mockLocal;

    @Mock
    private PropertyContainer mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        wrapper = spy(new PropertyWrapperForScripts());
        // Initialise the wrapper with the mocked containers.
        wrapper.setPropertyContainers(mockLocal, mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks to avoid cross‑test interference
        clearInvocations(wrapper, mockLocal, mockContext);
    }

    /**
     * Supplies the scenarios for the "Valid property retrieval" group.
     */
//     private static Stream<LookupScenario> validLookupScenarios() {
//         return Stream.of(new LookupScenario("existingKey", "valueFromLocalContainer", null, "valueFromLocalContainer", "When the key exists in the local PropertyContainer, p(key) should return the value from the local container."), new LookupScenario("contextOnlyKey", null, "valueFromContextContainer", "valueFromContextContainer", "When the key does not exist in the local container but exists in the context PropertyContainer, p(key) should return the value from the context container."));
//     }

    @Test
    void p_ShouldReturnValueReturnedByProperty() {
        // GIVEN
        String key = "someKey";
        String expectedValue = "expectedValue";
        // Spy the wrapper to stub the internal property(...) method
        PropertyWrapperForScripts spyWrapper = spy(new PropertyWrapperForScripts());
        spyWrapper.setPropertyContainers(mockLocal, mockContext);
        doReturn(expectedValue).when(spyWrapper).property(key);
        // WHEN
        String actual = spyWrapper.p(key);
        // THEN
        assertEquals(expectedValue, actual, "p(k) must return the same value as property(k)");
        verify(spyWrapper, times(1)).property(key);
    }

    @Test
    void p_ShouldReturnNullWhenPropertyReturnsNull() {
        // GIVEN
        String key = "nullKey";
        PropertyWrapperForScripts spyWrapper = spy(new PropertyWrapperForScripts());
        spyWrapper.setPropertyContainers(mockLocal, mockContext);
        doReturn(null).when(spyWrapper).property(key);
        // WHEN
        String actual = spyWrapper.p(key);
        // THEN
        assertNull(actual, "p(k) should propagate null from property(k)");
        verify(spyWrapper, times(1)).property(key);
    }

    @Test
    void p_ShouldDelegateToPropertyWithoutModifyingArguments() {
        // GIVEN
        String key = "unchangedKey";
        // Capture the argument passed to property(...)
        doAnswer(invocation -> {
            String passedKey = invocation.getArgument(0);
            assertEquals(key, passedKey, "property should receive the same key that p receives");
            return "dummy";
        }).when(wrapper).property(anyString());
        // WHEN
        wrapper.p(key);
        // THEN
        // Verification is performed inside the Answer; additionally ensure it was called once.
        verify(wrapper, times(1)).property(key);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validLookupScenarios")
//     void p_ShouldReturnValueFromLocalThenContext(LookupScenario scenario) {
//         // GIVEN – stub the containers according to the scenario
//         when(mockLocal.getProperty(scenario.key())).thenReturn(scenario.localValue());
//         when(mockContext.getProperty(scenario.key())).thenReturn(scenario.contextValue());
//         // WHEN
//         String actual = wrapper.p(scenario.key());
//         // THEN
//         assertEquals(scenario.expected(), actual, "p(k) must return the expected value based on container precedence.");
//         // Verify lookup order: local first, context only if local returned null
//         verify(mockLocal, times(1)).getProperty(scenario.key());
//         if (scenario.localValue() == null) {
//             verify(mockContext, times(1)).getProperty(scenario.key());
//         } else {
//             verify(mockContext, never()).getProperty(anyString());
//         }
//     }

    @Test
    void p_ShouldReturnNullWhenKeyIsUndefined() {
        // GIVEN – key absent from both containers
        String key = "missingKey";
        when(mockLocal.getProperty(key)).thenReturn(null);
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = wrapper.p(key);
        // THEN
        assertNull(actual, "Undefined keys must result in a null return value.");
        verify(mockLocal, times(1)).getProperty(key);
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void p_ShouldReturnNullWhenPropertyValueIsExplicitlyNull() {
        // GIVEN – local container contains the key but its value is null
        String key = "nullValueKey";
        when(mockLocal.getProperty(key)).thenReturn(null);
        // context not consulted
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = wrapper.p(key);
        // THEN
        assertNull(actual, "A key with a null value must yield null.");
        verify(mockLocal, times(1)).getProperty(key);
        verify(mockContext, never()).getProperty(anyString());
    }

    @Test
    void p_ShouldThrowNullPointerExceptionWhenKeyIsNull() {
        // GIVEN
        String nullKey = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> wrapper.p(nullKey), "Calling p(null) is expected to throw NullPointerException.");
    }

    @Test
    void p_ShouldReturnNullWhenKeyIsEmptyString() {
        // GIVEN – empty string key; containers will be asked but return null
        String emptyKey = "";
        when(mockLocal.getProperty(emptyKey)).thenReturn(null);
        when(mockContext.getProperty(emptyKey)).thenReturn(null);
        // WHEN
        String actual = wrapper.p(emptyKey);
        // THEN
        assertNull(actual, "An empty key should result in null because no property matches it.");
        verify(mockLocal, times(1)).getProperty(emptyKey);
        verify(mockContext, times(1)).getProperty(emptyKey);
    }

    @Test
    void p_ShouldThrowNullPointerExceptionWhenContainersAreUninitialised() {
        // GIVEN – a fresh wrapper without calling setPropertyContainers
        PropertyWrapperForScripts uninitWrapper = new PropertyWrapperForScripts();
        String key = "anyKey";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> uninitWrapper.p(key), "Calling p(k) before initialising containers must throw NullPointerException.");
    }
}