package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
// class StatusUtil_hasXMLParsingErrors_Test implements StatusManager {

    private Context context;

    private StatusUtil statusUtil;

    private final List<Status> statusList = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    /**
     * Sets the internal timestamp of a {@link StatusBase} instance via reflection.
     *
     * @param status    the status whose timestamp should be altered
     * @param timestamp the new timestamp (epoch ms)
     */
    private static void setTimestamp(StatusBase status, long timestamp) {
        try {
            Field tsField = StatusBase.class.getDeclaredField("timestamp");
            tsField.setAccessible(true);
            tsField.setLong(status, timestamp);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set timestamp via reflection", e);
        }
    }

    /**
     * Parameter provider that builds the different scenarios described in the
     * JSON test specification. Each {@code Arguments} instance contains:
     * <ul>
     *   <li>threshold to pass to {@code hasXMLParsingErrors}</li>
     *   <li>a {@code Runnable} that prepares the {@link StatusManager}</li>
     *   <li>the expected outcome (Boolean or expected exception class)</li>
     *   <li>a description for readability</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> xmlParsingErrorScenarios() {
        return Stream.of(// 1. No statuses at all → false
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
        }, false, "Empty StatusManager should return false"), // 2. One matching ERROR status → true
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
            ErrorStatus s = new ErrorStatus(CoreConstants.XML_PARSING + " – malformed", new Object());
            ctx.getStatusManager().add(s);
        }, true, "Single matching ERROR status returns true"), // 3. ERROR status without XML marker → false
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
            ErrorStatus s = new ErrorStatus("some other error", new Object());
            ctx.getStatusManager().add(s);
        }, false, "ERROR without XML marker should be ignored"), // 4. WARN level with XML marker → false
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
            WarnStatus s = new WarnStatus(CoreConstants.XML_PARSING + " – warning", new Object());
            ctx.getStatusManager().add(s);
        }, false, "WARN level should not be considered"), // 5. Exact age match (timestamp = now‑5000, threshold = now‑5000) → true
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
        }, true, "Exact age match (timestamp = now‑5000, threshold = now‑5000) → true"), // 6. Two errors, one newer than threshold → true
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
        }, true, "Two errors, one newer than threshold → true"), // 7. Null internal StatusManager should propagate NPE
        Arguments.of(0L, (Consumer<ContextBase>) ctx -> {
        }, NullPointerException.class, "Null internal StatusManager should propagate NPE"));
    }

    /**
     * Verify that an {@link ErrorStatus} whose message contains the XML‑parsing marker
     * is detected when the threshold includes the status timestamp.
     */
    @Test
    void hasXMLParsingErrors_detectsErrorWithinThreshold() {
        ErrorStatus xmlError = new ErrorStatus(CoreConstants.XML_PARSING + " – malformed", this);
        context.getStatusManager().add(xmlError);
        boolean result = statusUtil.hasXMLParsingErrors(0L);
        assertTrue(result, "XML parsing error should be detected when present");
    }

    /**
     * Verify that the method returns {@code false} when there are no error statuses
     * containing the XML‑parsing marker.
     */
    @Test
    void hasXMLParsingErrors_returnsFalseWhenNoMatchingError() {
        context.getStatusManager().add(new ErrorStatus("some other error", this));
        context.getStatusManager().add(new InfoStatus("just info", this));
        boolean result = statusUtil.hasXMLParsingErrors(0L);
        assertFalse(result, "Method should return false when no XML parsing error exists");
    }

    /**
     * Verify that an XML‑parsing error older than the supplied threshold is ignored.
     * The {@link StatusUtil#containsMatch(long, int, String)} implementation only
     * considers statuses whose timestamp is greater than the supplied threshold.
     */
    @Test
    void hasXMLParsingErrors_ignoresErrorOlderThanThreshold() {
        ErrorStatus xmlError = new ErrorStatus(CoreConstants.XML_PARSING + " – old error", this);
        context.getStatusManager().add(xmlError);
        long futureThreshold = System.currentTimeMillis() + 1_000;
        boolean result = statusUtil.hasXMLParsingErrors(futureThreshold);
        assertFalse(result, "Old XML parsing error should be ignored when threshold is newer");
    }

    /**
     * Verify that the method works correctly when the {@link StatusUtil} is constructed
     * with a {@link StatusManager} directly (instead of a {@link Context}).
     */
//     @Test
//     void hasXMLParsingErrors_usingStatusManagerConstructor() {
//         StatusManager sm = new BasicStatusManager();
//         StatusUtil su = new StatusUtil(sm);
//         su.addError(this, CoreConstants.XML_PARSING + " – direct manager", null);
//         boolean result = su.hasXMLParsingErrors(0L);
//         assertTrue(result, "XML parsing error should be detected when StatusUtil is built with a StatusManager");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("xmlParsingErrorScenarios")
//     void hasXMLParsingErrors_parameterized(long threshold, Runnable managerSetup, Object expected, String description) throws Exception {
//         // -----------------------------------------------------------------
//         // Special handling for cases that need dynamic timestamps or reflection
//         // -----------------------------------------------------------------
//         if (description.contains("Exact age match")) {
//             long now = System.currentTimeMillis();
//             long age = 5_000L;
//             ErrorStatus s = new ErrorStatus(CoreConstants.XML_PARSING + " – exact", new Object());
//             setTimestamp(s, now - age);
//             ContextBase ctx = new ContextBase();
//             ctx.getStatusManager().add(s);
//             threshold = now - age;
//             statusUtil = new StatusUtil(ctx);
//         } else if (description.contains("Two errors")) {
//             long now = System.currentTimeMillis();
//             ErrorStatus old = new ErrorStatus(CoreConstants.XML_PARSING + " – old", new Object());
//             setTimestamp(old, now - 4_000L);
//             ErrorStatus newer = new ErrorStatus(CoreConstants.XML_PARSING + " – newer", new Object());
//             setTimestamp(newer, now - 1_000L);
//             ContextBase ctx = new ContextBase();
//             ctx.getStatusManager().add(old);
//             ctx.getStatusManager().add(newer);
//             threshold = now - 3_000L;
//             statusUtil = new StatusUtil(ctx);
//         } else if (description.contains("Null internal StatusManager")) {
//             // Build a normal StatusUtil then nullify its internal StatusManager via reflection
//             StatusUtil su = new StatusUtil(context);
//             Field smField = StatusUtil.class.getDeclaredField("sm");
//             smField.setAccessible(true);
//             smField.set(su, null);
//             Assertions.assertThrows(NullPointerException.class, () -> su.hasXMLParsingErrors(threshold), "Expected NullPointerException when internal StatusManager is null");
//             return;
//         } else {
//             // Standard case – populate the test's context
//             managerSetup.accept((ContextBase) context);
//         }
//         // -----------------------------------------------------------------
//         // Execute the method under test
//         // -----------------------------------------------------------------
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows((Class<? extends Throwable>) expected, () -> statusUtil.hasXMLParsingErrors(threshold), "Expected exception was not thrown");
//         } else {
//             boolean result = statusUtil.hasXMLParsingErrors(threshold);
//             assertEquals(expected, result, "Unexpected result for threshold=" + threshold + " (" + description + ")");
//         }
//     }

    @Override
    public void add(Status status) {
        synchronized (statusList) {
            statusList.add(status);
        }
    }

    @Override
    public List<Status> getCopyOfStatusList() {
        synchronized (statusList) {
            return new ArrayList<>(statusList);
        }
    }

    // Helper methods that mimic the real StatusManager API.
//     @Override
//     public void addInfo(String msg) {
//         add(new InfoStatus(msg, origin, ex));
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         add(new InfoStatus(msg, this, ex));
//     }

//     @Override
//     public void addWarn(String msg) {
//         add(new WarnStatus(msg, origin, ex));
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         add(new WarnStatus(msg, this, ex));
//     }

//     @Override
//     public void addError(String msg) {
//         add(new ErrorStatus(msg, origin, ex));
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         add(new ErrorStatus(msg, this, ex));
//     }

    // and are therefore left with empty/default implementations.
//     @Override
//     public void addInfo(Object origin, String msg) {
//         add(new InfoStatus(msg, origin));
//     }

//     @Override
//     public void addInfo(Object origin, String msg, Throwable ex) {
//         add(new InfoStatus(msg, origin, ex));
//     }

//     @Override
//     public void addWarn(Object origin, String msg) {
//         add(new WarnStatus(msg, origin));
//     }

//     @Override
//     public void addWarn(Object origin, String msg, Throwable ex) {
//         add(new WarnStatus(msg, origin, ex));
//     }

//     @Override
//     public void addError(Object origin, String msg) {
//         add(new ErrorStatus(msg, origin));
//     }

//     @Override
//     public void addError(Object origin, String msg, Throwable ex) {
//         add(new ErrorStatus(msg, origin, ex));
//     }

    @Override
    public List<StatusListener> getCopyOfStatusListenerList() {
        return Collections.emptyList();
    }

    @Override
    public void clear() {
        synchronized (statusList) {
            statusList.clear();
        }
    }
}