package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_setMaxIndex_Test {

    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        policy = null;
    }

    private static Stream<Arguments> basicValuesProvider() {
        return Stream.of(// typical positive
        Arguments.of(5), // zero
        Arguments.of(0), // negative
        Arguments.of(-1), // extreme positive
        Arguments.of(Integer.MAX_VALUE), // extreme negative
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void setMaxIndex_ShouldUpdateInternalMaxIndex() {
        // Given: the default maxIndex (as defined in the constructor) is 7
        assertEquals(7, policy.getMaxIndex(), "Default maxIndex should be 7");
        // When: we set a new maxIndex value
        int newMax = 10;
        policy.setMaxIndex(newMax);
        // Then: getMaxIndex should return the newly set value
        assertEquals(newMax, policy.getMaxIndex(), "setMaxIndex should update the internal maxIndex field");
    }

    @Test
    void setMaxIndex_WithZeroOrNegative_ShouldStillUpdateValue() {
        // When: we set maxIndex to zero
        policy.setMaxIndex(0);
        assertEquals(0, policy.getMaxIndex(), "setMaxIndex should allow zero as a valid value");
        // When: we set maxIndex to a negative number
        policy.setMaxIndex(-5);
        assertEquals(-5, policy.getMaxIndex(), "setMaxIndex should allow negative values (no validation in method)");
    }

    @ParameterizedTest(name = "setMaxIndex({0}) should store the same value")
    @MethodSource("basicValuesProvider")
    void setMaxIndex_ShouldStoreProvidedValue(int input) {
        // When
        policy.setMaxIndex(input);
        // Then
        assertEquals(input, policy.getMaxIndex(), "getMaxIndex() should return the value that was set");
    }

    @Test
    @DisplayName("setMaxIndex called twice with different values – last one wins")
    void setMaxIndex_TwiceDifferentValues_LastValueIsKept() {
        // First assignment
        policy.setMaxIndex(3);
        assertEquals(3, policy.getMaxIndex(), "First setMaxIndex(3) should be stored");
        // Second assignment overwrites the first
        policy.setMaxIndex(10);
        assertEquals(10, policy.getMaxIndex(), "Second setMaxIndex(10) should overwrite the previous value");
    }

    @Test
    @DisplayName("setMaxIndex called twice with the same value – value stays unchanged")
    void setMaxIndex_TwiceSameValue_Idempotent() {
        policy.setMaxIndex(4);
        assertEquals(4, policy.getMaxIndex(), "Initial value should be 4");
        // second call with the same value
        policy.setMaxIndex(4);
        assertEquals(4, policy.getMaxIndex(), "Calling setMaxIndex(4) again should leave the value unchanged");
    }

    @Test
    @DisplayName("setMaxIndex does not affect previously set minIndex")
    void setMaxIndex_DoesNotAffectMinIndex() {
        // Arrange: set a known minIndex
        policy.setMinIndex(3);
        assertEquals(3, policy.getMinIndex(), "Pre‑condition: minIndex should be 3");
        // Act: change maxIndex
        policy.setMaxIndex(12);
        // Assert: minIndex remains unchanged
        assertEquals(3, policy.getMinIndex(), "setMaxIndex should not modify the minIndex field");
    }

    @Test
    @DisplayName("setMaxIndex can be smaller than minIndex – no validation performed")
    void setMaxIndex_SmallerThanMinIndex_StoredAsIs() {
        // Arrange: set minIndex higher than the upcoming maxIndex
        policy.setMinIndex(5);
        assertEquals(5, policy.getMinIndex(), "Pre‑condition: minIndex should be 5");
        // Act: set a smaller maxIndex
        policy.setMaxIndex(2);
        // Assert: maxIndex is stored even though it is less than minIndex
        assertEquals(2, policy.getMaxIndex(), "setMaxIndex should store the value even if it is less than minIndex");
    }

    @Test
    @DisplayName("setMaxIndex after policy.start() updates the field without exception")
    void setMaxIndex_AfterStart_UpdatesValue() {
        // Use a spy so that we can stub start() (which may require configuration)
        FixedWindowRollingPolicy spyPolicy = Mockito.spy(new FixedWindowRollingPolicy());
        // Stub start() to do nothing – we only care about setMaxIndex behaviour
        Mockito.doNothing().when(spyPolicy).start();
        // Act: start the policy and then set maxIndex
        // should not throw
        spyPolicy.start();
        spyPolicy.setMaxIndex(7);
        // Assert: the value is stored correctly
        assertEquals(7, spyPolicy.getMaxIndex(), "setMaxIndex should work after start() has been called");
    }

    @ParameterizedTest(name = "setMaxIndex({0}) should store large positive value")
    @ValueSource(ints = { 1000000, Integer.MAX_VALUE })
    void setMaxIndex_LargePositiveValues(int largeValue) {
        policy.setMaxIndex(largeValue);
        assertEquals(largeValue, policy.getMaxIndex(), "The large positive value should be stored correctly");
    }

    @Test
    @DisplayName("setMaxIndex with Integer.MIN_VALUE stores the extreme negative value")
    void setMaxIndex_WithIntegerMinValue() {
        policy.setMaxIndex(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, policy.getMaxIndex(), "Integer.MIN_VALUE should be stored without alteration");
    }
}
