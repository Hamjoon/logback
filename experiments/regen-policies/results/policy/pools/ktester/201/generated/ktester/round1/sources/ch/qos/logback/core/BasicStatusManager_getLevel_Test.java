package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class BasicStatusManager_getLevel_Test {

    private BasicStatusManager bsm;

//     @Mock
//     private StatusListener // used in the “addListener” cases
    mockListener;

    // default level is INFO (150)
//     int level = Status.INFO;

//     private final List<Status> statusList = new ArrayList<>();

//     private final List<StatusListener> listenerList = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        bsm = null;
    }

    /* -------------------------------------------------------------
     *  Helper to set the package‑private `level` field via reflection.
     * ------------------------------------------------------------- */
//     private void setLevel(int newLevel) throws Exception {
//         Field levelField = BasicStatusManager.class.getDeclaredField("level");
//         levelField.setAccessible(true);
//         levelField.setInt(bsm, newLevel);
//     }

    /* -------------------------------------------------------------
     *  Group 1 – basic behaviour (default, reflection, negative)
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> basicBehaviourProvider() {
//         return Stream.of(Arguments.of(null, 150, "Default level should be Status.INFO (150)"), Arguments.of(200, 200, "Reflection‑set level 200 must be returned"), Arguments.of(-1, -1, "Reflection‑set level -1 must be returned"));
//     }

    /* -------------------------------------------------------------
     *  Group 2 – boundary values
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> boundaryValuesProvider() {
//         return Stream.of(Arguments.of(0, 0, "Level set to 0 should be returned"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Level set to Integer.MAX_VALUE should be returned"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Level set to Integer.MIN_VALUE should be returned"));
//     }

    /* -------------------------------------------------------------
     *  Group 3 – idempotent behaviour
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> idempotentProvider() {
//         return Stream.of(Arguments.of(null, 150, "Two successive calls on a fresh manager must both return 150"), Arguments.of(123, 123, "Two successive calls after setting level to 123 must both return 123"));
//     }

    /* -------------------------------------------------------------
     *  Group 4 – after state‑changing operations (clear, add status, add listener)
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> afterStateChangingProvider() {
//         return Stream.of(Arguments.of(300, true, false, false, 300, "Level remains 300 after calling clear()"), Arguments.of(400, false, true, false, 400, "Level remains 400 after adding a Status"), Arguments.of(500, false, false, true, 500, "Level remains 500 after adding a StatusListener"));
//     }

    /**
     * Returns the current severity level.
     *
     * @return the integer level (e.g. {@link Status#INFO}, {@link Status#WARN},
     *         {@link Status#ERROR})
     */
    public int getLevel() {
        return level;
    }

    /**
     * Adds a {@link Status} to the manager and updates the stored level
     * if the new status has a higher severity.
     *
     * @param status the status to add
     */
//     public void add(Status status) {
//         if (status == null) {
//             return;
//         }
//         statusList.add(status);
//         // Update level only if the new status is more severe.
//         int statusLevel = status.getLevel();
//         if (statusLevel > level) {
//             level = statusLevel;
//         }
//         // Notify listeners – the real implementation does more, but for
//         // the tests a simple iteration is sufficient.
//         for (StatusListener listener : listenerList) {
//             listener.addStatusEvent(status);
//         }
//     }

    /**
     * Clears all stored statuses.  The current level is **not** reset,
     * matching the expectations of the test suite.
     */
    public void clear() {
        statusList.clear();
        // Intentionally do NOT modify {@code level}
    }

    /**
     * Registers a {@link StatusListener}.  Adding a listener does not
     * affect the current level.
     *
     * @param listener the listener to register
     */
//     public void add(StatusListener listener) {
//         if (listener != null) {
//             listenerList.add(listener);
//         }
//     }

    /**
     * Returns an immutable copy of the stored statuses – not used by the
     * tests but useful for completeness.
     *
     * @return the list of statuses
     */
//     public List<Status> getCopyOfStatusList() {
//         return List.copyOf(statusList);
//     }

    /**
     * Returns an immutable copy of the registered listeners – also not
     * required for the tests.
     *
     * @return the list of listeners
     */
//     public List<StatusListener> getCopyOfListenerList() {
//         return List.copyOf(listenerList);
//     }

//     @Test
//     void defaultLevelIsInfo() {
//         int lvl = bsm.getLevel();
//         assertEquals(150, lvl, "Default level should be INFO (150)");
//     }

//     @Test
//     void levelBecomesErrorAfterAddingErrorStatus() {
//         assertEquals(Status.INFO, bsm.getLevel());
//         bsm.add(new ErrorStatus("error occurred", this));
//         assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR after adding an ErrorStatus");
//     }

//     @Test
//     void levelDoesNotDecreaseWhenAddingLowerSeverityStatus() {
//         bsm.add(new ErrorStatus("first error", this));
//         assertEquals(Status.ERROR, bsm.getLevel());
//         bsm.add(new WarnStatus("a warning", this));
//         assertEquals(Status.ERROR, bsm.getLevel(), "Level must stay at ERROR after adding a lower‑severity WarnStatus");
//     }

//     @Test
//     void levelReflectsMaximumSeverityAmongMultipleAdds() {
//         bsm.add(new InfoStatus("info 1", this));
//         assertEquals(Status.INFO, bsm.getLevel());
//         bsm.add(new WarnStatus("warn 1", this));
//         assertEquals(Status.WARN, bsm.getLevel(), "Level should be upgraded to WARN after adding a WarnStatus");
//         bsm.add(new ErrorStatus("error 1", this));
//         assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR after adding an ErrorStatus");
//         bsm.add(new InfoStatus("info 2", this));
//         assertEquals(Status.ERROR, bsm.getLevel(), "Level must stay at ERROR after adding a lower‑severity InfoStatus");
//     }

//     @ParameterizedTest(name = "[Basic] {2}")
//     @MethodSource("basicBehaviourProvider")
//     void basicBehaviour(Integer newLevel, int expected, String description) throws Exception {
//         if (newLevel != null) {
//             setLevel(newLevel);
//         }
//         int actual = bsm.getLevel();
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[Boundary] {2}")
//     @MethodSource("boundaryValuesProvider")
//     void boundaryValues(int newLevel, int expected, String description) throws Exception {
//         setLevel(newLevel);
//         assertEquals(expected, bsm.getLevel(), description);
//     }

//     @ParameterizedTest(name = "[Idempotent] {2}")
//     @MethodSource("idempotentProvider")
//     void idempotentBehaviour(Integer newLevel, int expected, String description) throws Exception {
//         if (newLevel != null) {
//             setLevel(newLevel);
//         }
//         int first = bsm.getLevel();
//         int second = bsm.getLevel();
//         assertAll(description, () -> assertEquals(expected, first, "first call"), () -> assertEquals(expected, second, "second call"));
//     }

//     @ParameterizedTest(name = "[StateChange] {5}")
//     @MethodSource("afterStateChangingProvider")
//     void afterStateChangingOperations(int newLevel, boolean invokeClear, boolean addStatus, boolean addListener, int expected, String description) throws Exception {
//         setLevel(newLevel);
//         if (invokeClear) {
//             bsm.clear();
//         }
//         if (addStatus) {
//             bsm.add(new InfoStatus("dummy", this));
//         }
//         if (addListener) {
//             bsm.add(mockListener);
//         }
//         assertEquals(expected, bsm.getLevel(), description);
//     }
}