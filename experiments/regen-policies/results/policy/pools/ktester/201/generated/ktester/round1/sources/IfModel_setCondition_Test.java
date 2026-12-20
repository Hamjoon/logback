package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

@ExtendWith(MockitoExtension.class)
class IfModel_setCondition_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helpful if additional resources are added later.
        ifModel = null;
    }

    /**
     * Supplies test data for {@link #testSetCondition_basicAssignments}.
     *
     * @return a stream of arguments: condition value and the expected getter result
     */
    static Stream<Arguments> basicAssignmentsProvider() {
        // 10,000 characters
        String longString = "a".repeat(10_000);
        return Stream.of(// regular non‑empty string
        Arguments.of("simpleCondition", "simpleCondition"), // empty string
        Arguments.of("", ""), // null (no guard in the setter)
        Arguments.of(null, null), // leading and trailing whitespace
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "), // special characters
        Arguments.of("special!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "special!@#$%^&*()_+-=[]{}|;':\",.<>/?`~"), // very long string
        Arguments.of(longString, longString));
    }

    @Test
    void setCondition_ShouldStoreProvidedValue() {
        // given
        String condition = "someCondition";
        // when
        ifModel.setCondition(condition);
        // then
        assertEquals(condition, ifModel.getCondition(), "The condition set via setCondition should be returned by getCondition");
    }

    @Test
    void setCondition_WithNull_ShouldStoreNull() {
        // given
        String condition = null;
        // when
        ifModel.setCondition(condition);
        // then
        assertNull(ifModel.getCondition(), "Setting a null condition should result in a null value from getCondition");
    }

    /**
     * Parameterized test covering a variety of condition strings.
     *
     * @param condition the value passed to {@code setCondition}
     * @param expected  the expected result from {@code getCondition}
     */
    @ParameterizedTest(name = "setCondition({0}) → getCondition() = {1}")
    @MethodSource("basicAssignmentsProvider")
    void testSetCondition_basicAssignments(String condition, String expected) {
        // when
        ifModel.setCondition(condition);
        // then
        assertEquals(expected, ifModel.getCondition(), "getCondition() should return the exact value passed to setCondition");
    }

    /**
     * Verify that {@code setCondition} does not modify {@code branchState}
     * when it is initially {@code null}.
     */
    @Test
    void testSetCondition_branchStateUnaffected() {
        // Initially, branchState should be null.
        assertNull(ifModel.getBranchState(), "Initial branchState must be null");
        // First assignment
        ifModel.setCondition("firstCondition");
        assertEquals("firstCondition", ifModel.getCondition(), "Condition should be stored correctly");
        assertNull(ifModel.getBranchState(), "branchState must remain null after first setCondition");
        // Overwrite with a second condition
        ifModel.setCondition("secondCondition");
        assertEquals("secondCondition", ifModel.getCondition(), "Condition should be overwritten correctly");
        assertNull(ifModel.getBranchState(), "branchState must still remain null after second setCondition");
    }

    /**
     * Ensure that an already set {@code branchState} is preserved
     * after calling {@code setCondition}.
     */
    @Test
    void testSetCondition_branchStatePreservedAfterSet() {
        // Create a mock BranchState (the concrete type is not relevant for this test).
        BranchState mockState = mock(BranchState.class);
        // Set the branch state first.
        ifModel.setBranchState(mockState);
        assertSame(mockState, ifModel.getBranchState(), "branchState should be set to the mock instance");
        // Now set a condition.
        ifModel.setCondition("newCondition");
        assertEquals("newCondition", ifModel.getCondition(), "Condition should be stored correctly");
        // Verify that the branchState has not been altered.
        assertSame(mockState, ifModel.getBranchState(), "branchState must remain unchanged after setCondition");
    }
}