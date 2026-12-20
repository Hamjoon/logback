package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_getMinIndex_Test {

    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – not strictly required but clarifies intent
        policy = null;
    }

    @Test
    @DisplayName("Default minIndex should be 1 as defined by the constructor")
    void defaultMinIndexIsOne() {
        // given – the policy is instantiated in @BeforeEach
        // when
        int actualMinIndex = policy.getMinIndex();
        // then
        assertEquals(1, actualMinIndex, "FixedWindowRollingPolicy should initialise minIndex to 1");
    }

//     @Test
//     @DisplayName("setMinIndex updates the value returned by getMinIndex")
//     void setMinIndexUpdatesValue() {
//         // when
//         policy.setMinIndex(input);
//         int actual = policy.getMinIndex();
//         // then
//         assertEquals(expected, actual, "After calling setMinIndex(" + input + "), getMinIndex() should return the same value");
//     }

    @Test
    @DisplayName("setMinIndex with zero or negative values should still be reflected by getMinIndex")
    void setMinIndexWithNonPositiveValues() {
        // given
        int[] testValues = { 0, -3 };
        for (int val : testValues) {
            // when
            policy.setMinIndex(val);
            int actual = policy.getMinIndex();
            // then
            assertEquals(val, actual, "getMinIndex should return the value set by setMinIndex even if it is non‑positive");
        }
    }

    /* --------------------------------------------------------------
     *  Group: Default value before any configuration
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Default minIndex should be 0 for a newly created instance")
    void defaultMinIndexIsZero() {
        // given – a freshly constructed policy (handled by @BeforeEach)
        // when
        int actualMinIndex = policy.getMinIndex();
        // then
        assertEquals(0, actualMinIndex, "A newly created FixedWindowRollingPolicy should initialise minIndex to 0");
    }

    /* --------------------------------------------------------------
     *  Group: Interaction with start() method
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("start() must not alter minIndex after it has been set")
    void startDoesNotChangeMinIndex() {
        // given
        int configuredMin = 3;
        policy.setMinIndex(configuredMin);
        // when – invoke start() and ensure it does not throw (some policies require extra config,
        // but for the purpose of this unit test we only care about the minIndex field)
        assertDoesNotThrow(() -> policy.start(), "start() should not throw for this minimal configuration");
        // then – minIndex must remain unchanged
        assertEquals(configuredMin, policy.getMinIndex(), "start() must not modify the minIndex value that was set before the call");
    }
}