package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

// No Mockito usage, but kept to match template
@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getLevel_Test {

    private BasicStatusManager bsm;

    @Mock
    private StatusListener // used in the “addListener” cases
    mockListener;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        bsm = null;
    }

    /* -------------------------------------------------------------
     *  Helper to set the package‑private `level` field via reflection.
     * ------------------------------------------------------------- */
    private void setLevel(int newLevel) throws Exception {
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(bsm, newLevel);
    }

    /* -------------------------------------------------------------
     *  Group 1 – basic behaviour (default, reflection, negative)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(// default – no reflection, expect Status.INFO (150 per JSON)
        Arguments.of(null, 150, "Default level should be Status.INFO (150)"), // set to 200 via reflection
        Arguments.of(200, 200, "Reflection‑set level 200 must be returned"), // set to -1 via reflection
        Arguments.of(-1, -1, "Reflection‑set level -1 must be returned"));
    }

    /* -------------------------------------------------------------
     *  Group 2 – boundary values
     * ------------------------------------------------------------- */
    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of(0, 0, "Level set to 0 should be returned"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Level set to Integer.MAX_VALUE should be returned"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Level set to Integer.MIN_VALUE should be returned"));
    }

    /* -------------------------------------------------------------
     *  Group 3 – idempotent behaviour
     * ------------------------------------------------------------- */
    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(// two calls on a fresh instance, expect default 150
        Arguments.of(null, 150, "Two successive calls on a fresh manager must both return 150"), // set to 123, then call twice
        Arguments.of(123, 123, "Two successive calls after setting level to 123 must both return 123"));
    }

    /* -------------------------------------------------------------
     *  Group 4 – after state‑changing operations (clear, add status, add listener)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> afterStateChangingProvider() {
        return Stream.of(// clear does not affect level
        Arguments.of(300, true, false, false, 300, "Level remains 300 after calling clear()"), // add a dummy status does not affect level
        Arguments.of(400, false, true, false, 400, "Level remains 400 after adding a Status"), // add a listener does not affect level
        Arguments.of(500, false, false, true, 500, "Level remains 500 after adding a StatusListener"));
    }

    @Test
    void defaultLevelIsInfo() {
        // Given a freshly created manager
        // When we query its level
        int level = bsm.getLevel();
        // Then it should be INFO (150 according to the JSON expectations)
        assertEquals(150, level, "Default level should be INFO (150)");
    }

    @Test
    void levelBecomesErrorAfterAddingErrorStatus() {
        // Given an INFO level manager
        assertEquals(Status.INFO, bsm.getLevel());
        // When an error status is added
        bsm.add(new ErrorStatus("error occurred", this));
        // Then the level should be upgraded to ERROR
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR after adding an ErrorStatus");
    }

    @Test
    void levelDoesNotDecreaseWhenAddingLowerSeverityStatus() {
        // Given a manager that already saw an ERROR status
        bsm.add(new ErrorStatus("first error", this));
        assertEquals(Status.ERROR, bsm.getLevel());
        // When a WARN status is added afterwards
        bsm.add(new WarnStatus("a warning", this));
        // Then the level should remain ERROR
        assertEquals(Status.ERROR, bsm.getLevel(), "Level must stay at ERROR after adding a lower‑severity WarnStatus");
    }

    @Test
    void levelReflectsMaximumSeverityAmongMultipleAdds() {
        // Add statuses in increasing severity order
        bsm.add(new InfoStatus("info 1", this));
        assertEquals(Status.INFO, bsm.getLevel());
        bsm.add(new WarnStatus("warn 1", this));
        assertEquals(Status.WARN, bsm.getLevel(), "Level should be upgraded to WARN after adding a WarnStatus");
        bsm.add(new ErrorStatus("error 1", this));
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR after adding an ErrorStatus");
        // Adding another INFO should not change the level
        bsm.add(new InfoStatus("info 2", this));
        assertEquals(Status.ERROR, bsm.getLevel(), "Level must stay at ERROR after adding a lower‑severity InfoStatus");
    }

    @ParameterizedTest(name = "[Basic] {2}")
    @MethodSource("basicBehaviourProvider")
    void basicBehaviour(Integer newLevel, int expected, String description) throws Exception {
        if (newLevel != null) {
            setLevel(newLevel);
        }
        int actual = bsm.getLevel();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[Boundary] {2}")
    @MethodSource("boundaryValuesProvider")
    void boundaryValues(int newLevel, int expected, String description) throws Exception {
        setLevel(newLevel);
        assertEquals(expected, bsm.getLevel(), description);
    }

    @ParameterizedTest(name = "[Idempotent] {2}")
    @MethodSource("idempotentProvider")
    void idempotentBehaviour(Integer newLevel, int expected, String description) throws Exception {
        if (newLevel != null) {
            setLevel(newLevel);
        }
        // first call
        int first = bsm.getLevel();
        // second call
        int second = bsm.getLevel();
        assertAll(description, () -> assertEquals(expected, first, "first call"), () -> assertEquals(expected, second, "second call"));
    }

    @ParameterizedTest(name = "[StateChange] {5}")
    @MethodSource("afterStateChangingProvider")
    void afterStateChangingOperations(int newLevel, boolean invokeClear, boolean addStatus, boolean addListener, int expected, String description) throws Exception {
        // set the internal level first
        setLevel(newLevel);
        // perform the optional state‑changing operation(s)
        if (invokeClear) {
            bsm.clear();
        }
        if (addStatus) {
            // any concrete Status implementation works; use InfoStatus as a dummy.
            bsm.add(new InfoStatus("dummy", this));
        }
        if (addListener) {
            bsm.add(mockListener);
        }
        // verify that getLevel() still returns the value we set earlier
        assertEquals(expected, bsm.getLevel(), description);
    }
}
