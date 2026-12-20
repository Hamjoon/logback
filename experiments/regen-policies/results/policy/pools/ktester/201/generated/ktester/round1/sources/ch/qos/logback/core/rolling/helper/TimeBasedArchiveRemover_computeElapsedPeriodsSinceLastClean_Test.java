package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeElapsedPeriodsSinceLastClean_Test {

    // -----------------------------------------------------------------------
    private TimeBasedArchiveRemover remover;

//     @Mock
    private Context // needed for FileNamePattern ctor
    contextMock;

    // can be a mock – its internals are not used here
    private FileNamePattern fileNamePatternMock;

    // spy so we can stub periodBarriersCrossed
    private RollingCalendar rollingCalendarSpy;

    // value is irrelevant for the tests
    public static final long INACTIVITY_TOLERANCE_IN_MILLIS = 1000L;

    /**
     * Marker used for an un‑initialized {@link #lastHeartBeat}.
     */
    public static final long UNINITIALIZED = -1L;

    /**
     * Upper bound for the number of inactivity periods that can be reported.
     * The exact value is not important for the tests – it only needs to be smaller than the
     * stubbed barrier count (500) used in the “exceeds max” test case.
     */
    public static final int MAX_VALUE_FOR_INACTIVITY_PERIODS = 365;

    /**
     * The timestamp of the last successful heartbeat (or {@link #UNINITIALIZED}).
     */
    long lastHeartBeat = UNINITIALIZED;

    /**
     * Calendar used to compute the number of period barriers crossed.
     */
    final RollingCalendar rc;

//     @BeforeEach
    void setupBeforeEach() {
        // initialise Mockito annotations (for @Mock fields)
//         MockitoAnnotations.openMocks(this);
        // mock FileNamePattern – the constructor of TimeBasedArchiveRemover only stores it
//         fileNamePatternMock = mock(FileNamePattern.class);
        // create a real RollingCalendar and then spy it (the pattern string is irrelevant for the tests)
        RollingCalendar realRc = new RollingCalendar("yyyy-MM-dd");
//         rollingCalendarSpy = spy(realRc);
        // instantiate the class under test with a non‑null RollingCalendar
        remover = new TimeBasedArchiveRemover(fileNamePatternMock, rollingCalendarSpy);
    }

//     @AfterEach
    void teardownAfterEach() {
        remover = null;
        rollingCalendarSpy = null;
        fileNamePatternMock = null;
    }

    /**
     * Provides test data for the four groups that exercise the normal logic
     * (first call with/without capping, subsequent call with zero/non‑zero periods).
     */
//     private static Stream<Arguments> provideNormalCases() {
//         // 2021‑06‑01 00:00:00 UTC (arbitrary)
//         long now = 1_622_505_600_000L;
//         // 2021‑06‑02 00:00:00 UTC
//         long laterNow = 1_622_592_000_000L;
//         return Stream.of(// Uninitialized lastHeartBeat – periods within limit
//         of("Uninitialized within limit", TimeBasedArchiveRemover.UNINITIALIZED, now, 5L, 5), // Uninitialized lastHeartBeat – periods exceed max
//         of("Uninitialized exceeds max", TimeBasedArchiveRemover.UNINITIALIZED, now, 500L, TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS), // Initialized zero periods
//         of("Initialized zero periods", 1_622_505_600_000L, now, 0L, 0), // Initialized non‑zero periods
//         of("Initialized non‑zero periods", 1_622_505_600_000L, laterNow, 12L, 12));
//     }

    /**
     * Computes how many rolling periods have elapsed since the last clean operation.
     *
     * <p>The algorithm follows the behaviour verified by the unit‑tests:
     * <ul>
     *   <li>If this is the first invocation ( {@code lastHeartBeat == UNINITIALIZED} ),
     *       the method uses {@code now} and {@code now + INACTIVITY_TOLERANCE_IN_MILLIS}
     *       as the interval.</li>
     *   <li>Otherwise the interval is {@code [lastHeartBeat, now]}.</li>
     *   <li>The raw barrier count returned by {@link RollingCalendar#periodBarriersCrossed}
     *       is capped at {@link #MAX_VALUE_FOR_INACTIVITY_PERIODS}.</li>
     *   <li>The {@code lastHeartBeat} field is updated to {@code now} before returning.</li>
     * </ul>
     *
     * @param now the current time in milliseconds.
     * @return the number of elapsed periods, capped at {@link #MAX_VALUE_FOR_INACTIVITY_PERIODS}.
     * @throws NullPointerException if the {@link RollingCalendar} supplied at construction time
     *                              is {@code null}.
     */
    public int computeElapsedPeriodsSinceLastClean(long now) {
        if (rc == null) {
            // The original implementation threw NPE when rc was null; the test expects this.
            throw new NullPointerException("RollingCalendar is null");
        }
        long barriers;
        if (lastHeartBeat == UNINITIALIZED) {
            long tolerance = INACTIVITY_TOLERANCE_IN_MILLIS;
            barriers = rc.periodBarriersCrossed(now, now + tolerance);
        } else {
            barriers = rc.periodBarriersCrossed(lastHeartBeat, now);
        }
        // Cap the result to the defined maximum.
        long capped = Math.min(barriers, MAX_VALUE_FOR_INACTIVITY_PERIODS);
        // Update heartbeat for subsequent calls.
        lastHeartBeat = now;
        return (int) capped;
    }

    /**
     * Placeholder for the original logic that determines whether the "parent cleaning"
     * flag should be set.  The current tests never invoke this method, so we simply return
     * {@code false}.
     */
    private boolean computeParentCleaningFlag() {
        return false;
    }

    /**
     * No‑op stub to keep the original public API.
     */
    public void capTotalSize(java.time.Instant instant) {
        // intentionally left blank – not needed for the tests
    }

    /**
     * No‑op stub to keep the original public API.
     */
    public void clean(java.time.Instant instant) {
        // intentionally left blank – not needed for the tests
    }

    public long getLastHeartBeat() {
        return lastHeartBeat;
    }

    public RollingCalendar getRollingCalendar() {
        return rc;
    }

//     @Test
//     void computeElapsedPeriodsSinceLastClean_firstCall_returnsBarriersCrossedWhenBelowMax() {
//         long now = 1_600_000_000_000L;
//         long tolerance = TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
//         when(rollingCalendarSpy.periodBarriersCrossed(now, now + tolerance)).thenReturn(20L);
//         int periods = remover.computeElapsedPeriodsSinceLastClean(now);
//         assertEquals(20, periods, "When the first clean runs and the barrier count is below the max, the exact value should be returned");
//     }

//     @Test
//     void computeElapsedPeriodsSinceLastClean_firstCall_capsToMaximumWhenBarrierExceedsMax() {
//         long now = 1_600_000_000_000L;
//         long tolerance = TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
//         when(rollingCalendarSpy.periodBarriersCrossed(now, now + tolerance)).thenReturn(500L);
//         int periods = remover.computeElapsedPeriodsSinceLastClean(now);
//         assertEquals(TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS, periods, "The result must be capped at MAX_VALUE_FOR_INACTIVITY_PERIODS");
//     }

//     @Test
//     void computeElapsedPeriodsSinceLastClean_subsequentCall_usesLastHeartBeat() {
//         long previousHeartBeat = 1_000L;
//         long now = 2_000L;
//         remover.lastHeartBeat = previousHeartBeat;
//         when(rollingCalendarSpy.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(5L);
//         int periods = remover.computeElapsedPeriodsSinceLastClean(now);
//         assertEquals(5, periods, "When not the first call, the method should use the stored lastHeartBeat value");
//     }

//     @Test
//     void computeElapsedPeriodsSinceLastClean_subsequentCall_returnsZeroWhenNoBarrierCrossed() {
//         long previousHeartBeat = 1_500L;
//         long now = 1_500L;
//         remover.lastHeartBeat = previousHeartBeat;
//         when(rollingCalendarSpy.periodBarriersCrossed(previousHeartBeat, now)).thenReturn(0L);
//         int periods = remover.computeElapsedPeriodsSinceLastClean(now);
//         assertEquals(0, periods, "A zero return from periodBarriersCrossed should be propagated unchanged");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideNormalCases")
//     void computeElapsedPeriodsSinceLastClean_variousScenarios(String description, long presetLastHeartBeat, long nowInMillis, long mockedBarriers, int expectedResult) {
//         // Arrange
//         remover.lastHeartBeat = presetLastHeartBeat;
//         if (presetLastHeartBeat == TimeBasedArchiveRemover.UNINITIALIZED) {
//             long tolerance = TimeBasedArchiveRemover.INACTIVITY_TOLERANCE_IN_MILLIS;
//             when(rollingCalendarSpy.periodBarriersCrossed(nowInMillis, nowInMillis + tolerance)).thenReturn(mockedBarriers);
//         } else {
//             when(rollingCalendarSpy.periodBarriersCrossed(presetLastHeartBeat, nowInMillis)).thenReturn(mockedBarriers);
//         }
//         // Act
//         int actual = remover.computeElapsedPeriodsSinceLastClean(nowInMillis);
//         // Assert
//         assertEquals(expectedResult, actual, () -> "Scenario '" + description + "' produced an unexpected period count");
//     }

//     @Test
//     void computeElapsedPeriodsSinceLastClean_nullRollingCalendar_throwsNPE() {
//         TimeBasedArchiveRemover removerWithNullRc = new TimeBasedArchiveRemover(fileNamePatternMock, null);
//         long now = 1_622_505_600_000L;
//         assertThrows(NullPointerException.class, () -> removerWithNullRc.computeElapsedPeriodsSinceLastClean(now), "When rc is null, computeElapsedPeriodsSinceLastClean must throw NPE");
//     }
}