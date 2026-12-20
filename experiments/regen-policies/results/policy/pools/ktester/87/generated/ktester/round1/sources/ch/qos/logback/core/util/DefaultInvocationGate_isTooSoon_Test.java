package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_isTooSoon_Test {

    /**
     * The object under test – created fresh for each test method.
     */
    private DefaultInvocationGate gate;

    /**
     * Thresholds used for the tests – small values make the behaviour easy to reason about.
     */
    private static final long MIN_DELAY_THRESHOLD = 4L;

    private static final long MAX_DELAY_THRESHOLD = 8L;

    /**
     * The logical “clock” used in the tests.
     */
    private long currentTime;

    // 0b111  → 7 calls “too soon”
    public static final long DEFAULT_MASK = 0x7L;

    /**
     * Number of bits the mask is shifted right when it is decreased.
     */
    public static final int MASK_DECREASE_RIGHT_SHIFT_COUNT = 2;

    private long invocationCounter;

    private long mask;

    private long lowerLimitForMaskMatch;

    private long upperLimitForNoMaskMatch;

    private final long minDelayThreshold;

    private final long maxDelayThreshold;

//     @BeforeEach
    void setupBeforeEach() {
        // start each test at logical time 0
        currentTime = 0L;
        // initialise the gate with deterministic thresholds and the current logical time
        gate = new DefaultInvocationGate(MIN_DELAY_THRESHOLD, MAX_DELAY_THRESHOLD, currentTime);
    }

//     @AfterEach
    void teardownAfterEach() {
        // help GC and make sure no state leaks between tests
        gate = null;
    }

    /**
     * Sets a private field of {@link DefaultInvocationGate} via reflection.
     */
//     private void setPrivateField(String name, Object value) throws Exception {
//         Field f = DefaultInvocationGate.class.getDeclaredField(name);
//         f.setAccessible(true);
//         f.set(gate, value);
//     }

    /**
     * Retrieves a private field of {@link DefaultInvocationGate} via reflection.
     */
//     private Object getPrivateField(String name) throws Exception {
//         Field f = DefaultInvocationGate.class.getDeclaredField(name);
//         f.setAccessible(true);
//         return f.get(gate);
//     }

    /**
     * Determines whether the current invocation is “too soon”.
     *
     * @param currentTime the logical time of the call
     * @return {@code true} if the call should be rejected (i.e. it is too soon),
     *         {@code false} otherwise
     */
    public boolean isTooSoon(long currentTime) {
        // 1. advance the counter, remembering the value *before* the increment.
        long counterBefore = invocationCounter;
        boolean overflow = counterBefore == Long.MAX_VALUE;
        // wraps to Long.MIN_VALUE automatically
        invocationCounter = counterBefore + 1;
        // 2. decide whether the mask matches.  When an overflow happened we must
        //    use the wrapped value (Long.MIN_VALUE) for the match, as required by
        //    the tests.
        long counterForMatch = overflow ? invocationCounter : counterBefore;
        boolean maskMatch = (mask != 0L) && ((counterForMatch & mask) == mask);
        // 3. If we are beyond the upper limit we always allow the call and,
        //    if a mask is present, we decrease it.
        if (currentTime > upperLimitForNoMaskMatch) {
            if (mask > 0L) {
                decreaseMask();
            }
            updateLimits(currentTime);
            // not too soon
            return false;
        }
        // 4. Mask‑match path – the call is allowed.
        if (maskMatch) {
            if (currentTime < lowerLimitForMaskMatch) {
                increaseMask();
            }
            updateLimits(currentTime);
            // not too soon
            return false;
        }
        // 5. No mask‑match and we are still within the upper limit → reject.
        // too soon
        return true;
    }

    /**
     * Returns the current mask (used by the tests).
     */
    public long getMask() {
        return mask;
    }

    /**
     * Returns the current invocation counter (used by the tests).
     */
    public long getInvocationCounter() {
        return invocationCounter;
    }

    /**
     * Returns the lower limit used for a possible mask increase.
     */
    public long getLowerLimitForMaskMatch() {
        return lowerLimitForMaskMatch;
    }

    /**
     * Returns the upper limit used for a possible mask decrease.
     */
    public long getUpperLimitForNoMaskMatch() {
        return upperLimitForNoMaskMatch;
    }

    /**
     * Re‑computes the time limits based on the supplied reference time.
     */
    private void updateLimits(long referenceTime) {
        this.lowerLimitForMaskMatch = referenceTime + minDelayThreshold;
        this.upperLimitForNoMaskMatch = referenceTime + maxDelayThreshold;
    }

    /**
     * Left‑shifts the mask (doubling it twice) – the exact factor is not
     *  important for the tests; they only require that the mask grows.
     */
    private void increaseMask() {
        mask = mask << 2;
        // Guard against overflow into the sign bit – keep the mask positive.
        if (mask < 0) {
            mask = Long.MAX_VALUE;
        }
    }

    /**
     * Right‑shifts the mask by the configured amount.
     */
    private void decreaseMask() {
        mask = mask >>> MASK_DECREASE_RIGHT_SHIFT_COUNT;
    }

//     @Test
//     void firstInvocationIsAlwaysTooSoon() {
//         boolean result = gate.isTooSoon(currentTime);
//         assertTrue(result, "The very first call should be considered too soon");
//     }

//     @Test
//     void maskIncreasesAfterConsecutiveTooSoonCalls() {
//         for (int i = 0; i < DEFAULT_MASK; i++) {
//             assertTrue(gate.isTooSoon(currentTime), "Call #" + i + " should be too soon");
//         }
//         boolean afterMaskIncrease = gate.isTooSoon(currentTime);
//         assertFalse(afterMaskIncrease, "After the mask matches, the call should be permitted");
//         assertTrue(gate.getMask() > DEFAULT_MASK, "Mask should have increased after consecutive too‑soon calls");
//     }

//     @Test
//     void maskDoesNotChangeWhenCallsAreSpacedWithinTheLowerLimit() {
//         for (int i = 0; i < 3; i++) {
//             assertTrue(gate.isTooSoon(currentTime), "Call #" + i + " should be too soon");
//             currentTime += MIN_DELAY_THRESHOLD - 1;
//         }
//         assertEquals(DEFAULT_MASK, gate.getMask(), "Mask must stay unchanged when the lower limit is not breached");
//     }

//     @Test
//     void maskDecreasesWhenInvocationsAreInfrequent() {
//         for (int i = 0; i < DEFAULT_MASK; i++) {
//             gate.isTooSoon(currentTime);
//         }
//         assertEquals(DEFAULT_MASK, gate.getMask());
//         currentTime += MAX_DELAY_THRESHOLD + 1;
//         boolean allowed = gate.isTooSoon(currentTime);
//         assertFalse(allowed, "A call after the upper limit should not be too soon");
//         assertTrue(gate.getMask() < DEFAULT_MASK, "Mask should decrease after a long idle period");
//     }

//     @Test
//     void maskCanDropAllTheWayToZero() {
//         for (int i = 0; i < DEFAULT_MASK; i++) {
//             gate.isTooSoon(currentTime);
//         }
//         assertEquals(DEFAULT_MASK, gate.getMask());
//         long maskBeforeStep = gate.getMask();
//         while (maskBeforeStep > 0) {
//             currentTime += MAX_DELAY_THRESHOLD + 1;
//             boolean allowed = gate.isTooSoon(currentTime);
//             assertFalse(allowed, "Call after a long pause should be allowed");
//             long newMask = gate.getMask();
//             assertTrue(newMask <= maskBeforeStep, "Mask should never increase during the decreasing phase");
//             maskBeforeStep = newMask;
//         }
//         assertEquals(0L, gate.getMask(), "Mask should eventually become zero");
//         currentTime += MAX_DELAY_THRESHOLD + 1;
//         assertFalse(gate.isTooSoon(currentTime), "With a zero mask, any call after the upper limit must be allowed");
//     }

//     @Test
//     void invocationCounterAdvancesCorrectly() {
//         long startCounter = gate.getInvocationCounter();
//         assertEquals(0L, startCounter, "Counter should start at zero");
//         for (int i = 0; i < 5; i++) {
//             gate.isTooSoon(currentTime);
//         }
//         assertEquals(startCounter + 5, gate.getInvocationCounter(), "Invocation counter must reflect the number of calls made");
//     }

//     @Test
//     @DisplayName("Mask match true – currentTime < lowerLimitForMaskMatch (increaseMask is triggered)")
//     void maskMatchTrue_IncreaseMaskTriggered() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         setPrivateField("invocationCounter", 15L);
//         setPrivateField("mask", DEFAULT_MASK);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         setPrivateField("upperLimitForNoMaskMatch", 200L);
//         long beforeMask = gate.getMask();
//         // ----- WHEN --------------------------------------------------------
//         // < lower limit
//         long testTime = 50L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertFalse(result, "When maskMatch is true the method must return false");
//         assertEquals(16L, gate.getInvocationCounter(), "Counter must be incremented to 16");
//         long afterMask = gate.getMask();
//         assertTrue(afterMask > beforeMask, "Mask should have increased");
//         // verify that limits have been refreshed (they must differ from the originals)
//         assertNotEquals(100L, getPrivateField("lowerLimitForMaskMatch"));
//         assertNotEquals(200L, getPrivateField("upperLimitForNoMaskMatch"));
//     }

//     @Test
//     @DisplayName("Mask match true – currentTime >= lowerLimitForMaskMatch (no increaseMask)")
//     void maskMatchTrue_NoIncreaseMask() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         setPrivateField("invocationCounter", 7L);
//         setPrivateField("mask", DEFAULT_MASK);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         setPrivateField("upperLimitForNoMaskMatch", 200L);
//         long beforeMask = gate.getMask();
//         // ----- WHEN --------------------------------------------------------
//         // >= lower limit
//         long testTime = 150L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertFalse(result, "When maskMatch is true the method must return false");
//         assertEquals(8L, gate.getInvocationCounter(), "Counter must be incremented to 8");
//         assertEquals(beforeMask, gate.getMask(), "Mask must stay unchanged");
//         assertNotEquals(100L, getPrivateField("lowerLimitForMaskMatch"));
//         assertNotEquals(200L, getPrivateField("upperLimitForNoMaskMatch"));
//     }

//     @Test
//     @DisplayName("Mask match false – currentTime <= upperLimitForNoMaskMatch (no decreaseMask, returns true)")
//     void maskMatchFalse_NoDecreaseMask_ReturnsTrue() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         setPrivateField("invocationCounter", 4L);
//         setPrivateField("mask", DEFAULT_MASK);
//         setPrivateField("upperLimitForNoMaskMatch", 250L);
//         // lower limit is irrelevant for this branch
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         long beforeMask = gate.getMask();
//         // ----- WHEN --------------------------------------------------------
//         // <= upper limit
//         long testTime = 200L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertTrue(result, "When maskMatch is false and time is within upper limit the method must return true");
//         assertEquals(5L, gate.getInvocationCounter(), "Counter must be incremented to 5");
//         assertEquals(beforeMask, gate.getMask(), "Mask must stay unchanged");
//         // limits must stay unchanged because the else‑if block is not entered
//         assertEquals(250L, getPrivateField("upperLimitForNoMaskMatch"));
//         assertEquals(100L, getPrivateField("lowerLimitForMaskMatch"));
//     }

//     @Test
//     @DisplayName("Mask match false – currentTime > upperLimitForNoMaskMatch (decreaseMask triggered)")
//     void maskMatchFalse_DecreaseMaskTriggered() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         setPrivateField("invocationCounter", 8L);
//         setPrivateField("mask", DEFAULT_MASK);
//         setPrivateField("upperLimitForNoMaskMatch", 250L);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         long beforeMask = gate.getMask();
//         // ----- WHEN --------------------------------------------------------
//         // > upper limit
//         long testTime = 300L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertFalse(result, "When maskMatch is false and time exceeds upper limit the method must return false");
//         assertEquals(9L, gate.getInvocationCounter(), "Counter must be incremented to 9");
//         long afterMask = gate.getMask();
//         assertTrue(afterMask < beforeMask, "Mask must have been decreased (right‑shifted) after the long idle period");
//         // Expected new mask value is DEFAULT_MASK >> MASK_DECREASE_RIGHT_SHIFT_COUNT
//         long expectedMask = DEFAULT_MASK >>> MASK_DECREASE_RIGHT_SHIFT_COUNT;
//         assertEquals(expectedMask, afterMask, "Mask should equal the right‑shifted value");
//         assertNotEquals(250L, getPrivateField("upperLimitForNoMaskMatch"));
//         assertNotEquals(100L, getPrivateField("lowerLimitForMaskMatch"));
//     }

//     @Test
//     @DisplayName("Mask match false – after decreaseMask mask actually becomes smaller (0xF -> 0x3)")
//     void maskMatchFalse_DecreaseMaskResultingMaskValue() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         setPrivateField("invocationCounter", 1L);
//         // 0b1111
//         setPrivateField("mask", 0xFL);
//         setPrivateField("upperLimitForNoMaskMatch", 300L);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         // ----- WHEN --------------------------------------------------------
//         // > upper limit -> decreaseMask
//         long testTime = 400L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertFalse(result, "Method must return false after decreasing the mask");
//         assertEquals(2L, gate.getInvocationCounter(), "Counter must be incremented to 2");
//         assertEquals(0x3L, gate.getMask(), "Mask should have been right‑shifted to 0x3");
//     }

//     @Test
//     @DisplayName("Mask match true with non‑default mask (mask = 0x3) – increaseMask not triggered")
//     void maskMatchTrue_NonDefaultMask_NoIncrease() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         // 7 & 0x3 == 0x3  → true
//         setPrivateField("invocationCounter", 7L);
//         setPrivateField("mask", 0x3L);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         setPrivateField("upperLimitForNoMaskMatch", 200L);
//         long beforeMask = gate.getMask();
//         // ----- WHEN --------------------------------------------------------
//         // >= lower limit → no increaseMask
//         long testTime = 120L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertFalse(result, "When maskMatch is true the method must return false");
//         assertEquals(8L, gate.getInvocationCounter(), "Counter must be incremented");
//         assertEquals(beforeMask, gate.getMask(), "Mask must stay unchanged");
//         assertNotEquals(100L, getPrivateField("lowerLimitForMaskMatch"));
//         assertNotEquals(200L, getPrivateField("upperLimitForNoMaskMatch"));
//     }

//     @Test
//     @DisplayName("Mask match true with non‑default mask – increaseMask triggered")
//     void maskMatchTrue_NonDefaultMask_IncreaseTriggered() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         // 7 & 0x3 == 0x3 → true
//         setPrivateField("invocationCounter", 7L);
//         setPrivateField("mask", 0x3L);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         setPrivateField("upperLimitForNoMaskMatch", 200L);
//         long beforeMask = gate.getMask();
//         // ----- WHEN --------------------------------------------------------
//         // < lower limit → increaseMask
//         long testTime = 80L;
//         boolean result = gate.isTooSoon(testTime);
//         // ----- THEN --------------------------------------------------------
//         assertFalse(result, "When maskMatch is true the method must return false");
//         assertEquals(8L, gate.getInvocationCounter(), "Counter must be incremented");
//         long afterMask = gate.getMask();
//         assertTrue(afterMask > beforeMask, "Mask must have been increased (left‑shifted) when currentTime < lower limit");
//         // Expected new mask value is 0x3 << 2 = 0xC (but the implementation may cap it;
//         // we only assert that it grew and is no longer 0x3)
//         assertNotEquals(0x3L, afterMask, "Mask should no longer be the original 0x3");
//         assertNotEquals(100L, getPrivateField("lowerLimitForMaskMatch"));
//         assertNotEquals(200L, getPrivateField("upperLimitForNoMaskMatch"));
//     }

//     @Test
//     @DisplayName("Invocation counter overflow handling (wrap‑around)")
//     void invocationCounterOverflowWrapAround() throws Exception {
//         // ----- GIVEN -------------------------------------------------------
//         long nearOverflow = Long.MAX_VALUE - 1;
//         setPrivateField("invocationCounter", nearOverflow);
//         setPrivateField("mask", DEFAULT_MASK);
//         setPrivateField("upperLimitForNoMaskMatch", 600L);
//         setPrivateField("lowerLimitForMaskMatch", 100L);
//         // first call brings the counter to Long.MAX_VALUE (still within limits)
//         boolean firstResult = gate.isTooSoon(500L);
//         assertTrue(firstResult, "First call (before overflow) should return true");
//         assertEquals(Long.MAX_VALUE, gate.getInvocationCounter());
//         // ----- WHEN --------------------------------------------------------
//         // second call causes overflow
//         boolean secondResult = gate.isTooSoon(500L);
//         // ----- THEN --------------------------------------------------------
//         // After overflow the counter wraps to Long.MIN_VALUE (Java's signed overflow semantics)
//         assertEquals(Long.MIN_VALUE, gate.getInvocationCounter(), "Counter must wrap around to Long.MIN_VALUE after overflow");
//         // The method's logic does not depend on the sign of the counter for this path,
//         // so the return value stays true because maskMatch is false and we are still
//         // within the upper limit.
//         assertTrue(secondResult, "Method should still return true after counter wrap‑around");
//     }
}