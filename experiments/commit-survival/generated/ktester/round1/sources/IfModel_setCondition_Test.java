package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

class IfModel_setCondition_Test {

    /**
     * Instance of the class under test, created before each test.
     */
    private IfModel ifModel;

    /**
     * Sample condition value used in the "given" phase of the tests.
     */
    private static final String SAMPLE_CONDITION = "someCondition";

    /**
     * Sample condition value representing a {@code null} scenario.
     */
    private static final String NULL_CONDITION = null;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector
        // and makes the intent of test isolation clear.
        ifModel = null;
    }

    /**
     * Provides a stream of edge‑case inputs together with the expected
     * retrieved value. Each argument consists of:
     * <ul>
     *   <li>the condition to set</li>
     *   <li>a human‑readable description (used only for documentation)</li>
     * </ul>
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("", "empty string"), Arguments.of("   ", "whitespace‑only string"), Arguments.of("!@#$%^&*()", "special characters"), Arguments.of("こんにちは", "Unicode (Japanese) characters"), Arguments.of("\n", "newline character"), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "very long string (200 'a's)"));
    }

    @Test
    @DisplayName("setCondition should store the provided non‑null string")
    void setCondition_ShouldStoreProvidedValue() {
        // given
        String condition = SAMPLE_CONDITION;
        // when
        ifModel.setCondition(condition);
        // then
        assertEquals(condition, ifModel.getCondition(), "The condition retrieved via getCondition() must match the value set by setCondition()");
    }

    @Test
    @DisplayName("setCondition should accept and store a null value")
    void setCondition_ShouldAcceptNull() {
        // given
        String condition = NULL_CONDITION;
        // when
        ifModel.setCondition(condition);
        // then
        assertNull(ifModel.getCondition(), "When a null condition is set, getCondition() should return null");
    }

    @Test
    @DisplayName("Subsequent call to setCondition overwrites previous value")
    void setCondition_OverwritesPreviousValue() {
        // given
        String first = "firstValue";
        String second = "secondValue";
        // when
        ifModel.setCondition(first);
        ifModel.setCondition(second);
        // then
        assertEquals(second, ifModel.getCondition(), "The second call to setCondition must replace the earlier stored value");
    }

    @ParameterizedTest(name = "setCondition with {1}")
    @MethodSource("edgeCaseProvider")
    @DisplayName("setCondition should correctly store various edge‑case strings")
    void setCondition_EdgeCases(String condition, String description) {
        // given – condition supplied via the parameterized source
        // when
        ifModel.setCondition(condition);
        // then
        assertEquals(condition, ifModel.getCondition(), () -> "Edge case [" + description + "] must be stored unchanged");
    }

    @Test
    @DisplayName("setCondition does not modify an already set BranchState")
    void setCondition_DoesNotAffectBranchState() {
        // given: set a known BranchState via the boolean overload
        ifModel.setBranchState(true);
        BranchState beforeState = ifModel.getBranchState();
        // when: change the condition
        ifModel.setCondition("newConditionAfterBranchStateSet");
        // then: the BranchState must be exactly the same instance as before
        BranchState afterState = ifModel.getBranchState();
        assertSame(beforeState, afterState, "Calling setCondition must not alter the existing BranchState");
        assertEquals("newConditionAfterBranchStateSet", ifModel.getCondition(), "Condition should be updated independently of BranchState");
    }
}