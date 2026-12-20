package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

@ExtendWith(MockitoExtension.class)
class IfModel_mirror_Test {

    /**
     * Target instance on which {@code mirror} is invoked.
     */
    private IfModel target;

    /**
     * Source instance that provides the state to be mirrored.
     */
    private IfModel source;

    /**
     * Mocked {@code BranchState} used for verification.
     */
    @Mock
    private BranchState mockBranchState;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh instances before each test.
        target = new IfModel();
        source = new IfModel();
        // Initialise source with known values.
        source.setCondition("initial-condition");
        source.setBranchState(mockBranchState);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        Mockito.reset(mockBranchState);
    }

    /**
     * Provides invalid {@link Model} arguments for {@link #mirror_invalidSource_throwsException}.
     *
     * <ul>
     *   <li>null – should trigger {@link NullPointerException}</li>
     *   <li>a {@link Model} instance that is not an {@link IfModel} – should trigger {@link ClassCastException}</li>
     * </ul>
     */
    private static Stream<Arguments> provideInvalidModels() {
        // Anonymous subclass of Model to act as a non‑IfModel instance.
        Model nonIfModel = new Model() {
        };
        return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of(nonIfModel, ClassCastException.class));
    }

    @Test
    void mirror_copiesConditionAndBranchState() {
        // GIVEN – the source already contains a condition and a branch state
        // (set in @BeforeEach)
        // WHEN – we mirror the source into the target
        target.mirror(source);
        // THEN – the target should have the same condition and branch state
        assertEquals(source.getCondition(), target.getCondition(), "Condition should be copied from source to target");
        assertSame(source.getBranchState(), target.getBranchState(), "BranchState reference should be copied from source to target");
    }

    @Test
    void mirror_overwritesExistingValues() {
        // GIVEN – target already has different values
        target.setCondition("different-condition");
        BranchState anotherMockState = mock(BranchState.class);
        target.setBranchState(anotherMockState);
        // WHEN – mirror is invoked
        target.mirror(source);
        // THEN – target's previous values are overwritten
        assertEquals("initial-condition", target.getCondition(), "Condition should be overwritten by source's value");
        assertSame(mockBranchState, target.getBranchState(), "BranchState should be overwritten by source's value");
    }

    @Test
    void mirror_withNullSource_throwsNullPointerException() {
        // GIVEN – a null source
        Model nullModel = null;
        // WHEN / THEN – invoking mirror with null should result in NPE
        assertThrows(NullPointerException.class, () -> target.mirror(nullModel));
    }

    @ParameterizedTest(name = "{index}: mirror throws {1} for input {0}")
    @MethodSource("provideInvalidModels")
    void mirror_invalidSource_throwsException(Model invalidModel, Class<? extends Throwable> expectedException) {
        // WHEN / THEN – invoking mirror with an invalid source should throw the expected exception
        assertThrows(expectedException, () -> target.mirror(invalidModel));
    }
}