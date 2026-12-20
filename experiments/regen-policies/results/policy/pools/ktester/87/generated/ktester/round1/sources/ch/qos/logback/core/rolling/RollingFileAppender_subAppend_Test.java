package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import java.io.File;
import java.io.IOException;
import ch.qos.logback.core.encoder.Encoder;
import java.util.concurrent.locks.Lock;
import java.io.FileWriter;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
class RollingFileAppender_subAppend_Test {

    RollingFileAppender<Object> appender;

    File tempFile;

//     @Mock
    TriggeringPolicy<Object> mockTriggeringPolicy;

//     @Mock
    RollingPolicy mockRollingPolicy;

//     @Mock
    Encoder<Object> // used to force an exception from super.subAppend
    mockEncoder;

    /* --------------------------------------------------------------------- *
     *  Fields accessed directly by the test suite (package‑private)        *
     * --------------------------------------------------------------------- */
//     TriggeringPolicy<E> triggeringPolicy;

    RollingPolicy rollingPolicy;

    /**
     * lock used to guard the triggering‑policy check
     */
    final Lock triggeringPolicyLock = new ReentrantLock();

    /**
     * the file that is currently being written to
     */
    File currentlyActiveFile;

    /* --------------------------------------------------------------------- *
     *  Configuration fields                                               *
     * --------------------------------------------------------------------- */
//     private Encoder<E> encoder;

    private ContextBase context;

    // path supplied via setFile()
    private String fileName;

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that the FileAppender can write to.
        tempFile = File.createTempFile("rfa-test-", ".log");
        tempFile.deleteOnExit();
        // Initialise the appender under test.
        appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        // Use a harmless encoder – individual tests replace it when needed.
//         appender.setEncoder(new DummyEncoder<>());
        // Required by FileAppender.
        appender.setFile(tempFile.getAbsolutePath());
        // Wire the (mocked) policies.
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // The appender expects a non‑null currently active file.
        appender.currentlyActiveFile = tempFile;
        /* --------------------------------------------------------------
         * Stub the mocked RollingPolicy so that a call to rollover()
         * does not trigger a NullPointerException.
         *
         * The real RollingPolicy would provide a file name pattern and
         * an active file name.  For the purpose of these unit‑tests we
         * only need to return a valid file name.
         * -------------------------------------------------------------- */
//         when(mockRollingPolicy.getActiveFileName()).thenReturn(tempFile.getAbsolutePath());
        //         when(mockRollingPolicy.getActiveFile()).thenReturn(tempFile);
        // The rollover itself does nothing – we only want to verify that it was
        // invoked.
//         doNothing().when(mockRollingPolicy).rollover();
    }

//     @AfterEach
    void teardownAfterEach() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verifies that the internal lock has been released.  The method attempts to
     * acquire the lock with {@code tryLock()} – it must succeed if the lock was
     * correctly released in the {@code finally} block of {@code subAppend}.
     */
//     private void assertLockReleased() {
//         Lock lock = appender.triggeringPolicyLock;
//         assertTrue(lock.tryLock(), "Lock should have been released after subAppend");
//         // Release it again so that later tests are not affected.
//         lock.unlock();
//     }

    /* --------------------------------------------------------------------- *
     *  Public configuration API                                            *
     * --------------------------------------------------------------------- */
    public void setContext(ContextBase context) {
        this.context = context;
    }

//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    public void setFile(String file) {
        this.fileName = file;
        this.currentlyActiveFile = new File(file);
    }

//     public void setTriggeringPolicy(TriggeringPolicy<E> tp) {
//         this.triggeringPolicy = tp;
//     }

    public void setRollingPolicy(RollingPolicy rp) {
        this.rollingPolicy = rp;
    }

    /**
     * Implements the logic that decides whether a rollover should be
     * performed before delegating to the underlying writer.
     *
     * @param event the logging event
     */
//     public void subAppend(E event) {
//         // 1️⃣  Guard against a missing triggering policy – the original
//         //     implementation throws a NullPointerException.
//         if (triggeringPolicy == null) {
//             throw new NullPointerException("TriggeringPolicy is null");
//         }
//         // 2️⃣  Acquire the lock, decide whether to rollover and always
//         //     release the lock in a finally‑block.
//         triggeringPolicyLock.lock();
//         try {
//             // The policy may itself throw; we simply propagate the exception.
//             if (triggeringPolicy.isTriggeringEvent(currentlyActiveFile, event)) {
//                 // If a rolling policy is configured we delegate to it.
//                 if (rollingPolicy != null) {
//                     rollover();
//                 }
//             }
//         } finally {
//             // Ensure the lock is always released.
//             triggeringPolicyLock.unlock();
//         }
//         // 3️⃣  Write the event using the encoder – any RuntimeException
//         //     (including the one we force in the tests) must propagate.
//         write(event);
//     }

    /**
     * Calls the configured {@link RollingPolicy}'s {@code rollover()} method.
     */
    protected void rollover() {
        rollingPolicy.rollover();
    }

    /**
     * Writes the encoded event to the currently active file.
     *
     * @param event the logging event
     */
//     private void write(E event) {
//         if (encoder == null) {
//             // This mirrors the behaviour of the real Logback appender.
//             throw new IllegalStateException("No encoder set for appender");
//         }
//         // Encode the event – the encoder may throw an unchecked exception,
//         // which we deliberately let bubble up.
//         byte[] bytes = encoder.encode(event);
//         try (FileWriter fw = new FileWriter(currentlyActiveFile, true)) {
//             fw.write(new String(bytes));
//         } catch (IOException ioe) {
//             // Wrap checked exceptions in a RuntimeException to keep the API
//             // identical to the original implementation.
//             throw new RuntimeException(ioe);
//         }
//     }

    /* --------------------------------------------------------------------- *
     *  Helper getters (used by the test suite)                             *
     * --------------------------------------------------------------------- */
//     public TriggeringPolicy<E> getTriggeringPolicy() {
//         return triggeringPolicy;
//     }

//     @Test
//     void subAppend_triggersRolloverWhenPolicySaysTrue() {
//         // GIVEN
//         Object event = new Object();
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(true);
//         // Spy on the appender to verify that rollover() is invoked.
//         RollingFileAppender<Object> spyAppender = spy(appender);
//         // WHEN
//         spyAppender.subAppend(event);
//         // THEN
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
//         verify(spyAppender, times(1)).rollover();
//         assertTrue(tempFile.length() >= 0L, "File should exist after subAppend");
//     }

//     @Test
//     void subAppend_doesNotTriggerRolloverWhenPolicySaysFalse() {
//         // GIVEN
//         Object event = new Object();
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(false);
//         RollingFileAppender<Object> spyAppender = spy(appender);
//         // WHEN
//         spyAppender.subAppend(event);
//         // THEN
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
//         verify(spyAppender, never()).rollover();
//         assertTrue(tempFile.length() >= 0L, "File should exist after subAppend");
//     }

//     @Test
//     void subAppend_propagatesExceptionFromTriggeringPolicy() {
//         Object event = "trigger-exception";
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenThrow(new RuntimeException("policy failure"));
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.subAppend(event));
//         assertEquals("policy failure", thrown.getMessage());
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
//         assertLockReleased();
//     }

//     @Test
//     void subAppend_propagatesExceptionFromRollover() {
//         Object event = "trigger-true-rollover-exception";
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(true);
//         RollingFileAppender<Object> spyAppender = spy(appender);
//         doThrow(new RuntimeException("rollover failure")).when(spyAppender).rollover();
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(event));
//         assertEquals("rollover failure", thrown.getMessage());
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
//         verify(spyAppender, times(1)).rollover();
//         assertLockReleased();
//     }

//     @Test
//     void subAppend_throwsWhenTriggeringPolicyIsNull() {
//         appender.setTriggeringPolicy(null);
//         Object event = null;
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.subAppend(event));
//         assertLockReleased();
//     }

//     @Test
//     void subAppend_propagatesExceptionWhenCurrentlyActiveFileIsNull() {
//         appender.currentlyActiveFile = null;
//         Object event = "any-event";
//         when(mockTriggeringPolicy.isTriggeringEvent(isNull(), eq(event))).thenThrow(new NullPointerException("active file is null"));
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.subAppend(event));
//         assertEquals("active file is null", thrown.getMessage());
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(isNull(), eq(event));
//         assertLockReleased();
//     }

//     @Test
//     void subAppend_propagatesExceptionFromSuperWhenPolicyIsFalse() throws Exception {
//         Object event = "trigger-false-super-exception";
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(false);
//         // Replace the encoder with a mock that throws an unchecked exception.
//         appender.setEncoder(mockEncoder);
//         doThrow(new RuntimeException("encoder failure")).when(mockEncoder).encode(event);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.subAppend(event));
//         assertEquals("encoder failure", thrown.getMessage());
//         // Rollover must not have been invoked.
//         RollingFileAppender<Object> spyAppender = spy(appender);
//         verify(spyAppender, never()).rollover();
//         assertLockReleased();
//     }

//     @Test
//     void subAppend_propagatesExceptionFromSuperWhenPolicyIsTrue() throws Exception {
//         Object event = "trigger-true-super-exception";
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(true);
//         // Force super.subAppend to throw via the encoder.
//         appender.setEncoder(mockEncoder);
//         doThrow(new RuntimeException("encoder failure")).when(mockEncoder).encode(event);
//         RollingFileAppender<Object> spyAppender = spy(appender);
//         // Stub rollover to succeed – we only care about its invocation.
//         doNothing().when(spyAppender).rollover();
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(event));
//         assertEquals("encoder failure", thrown.getMessage());
//         verify(spyAppender, times(1)).rollover();
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
//         assertLockReleased();
//     }

//     @Test
//     void subAppend_nullEvent_propagatesExceptionFromSuper() {
//         // Assume the policy safely returns false for a null event.
//         when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), isNull())).thenReturn(false);
//         // Encoder will receive a null event and throw NPE.
//         appender.setEncoder(mockEncoder);
//         doThrow(new NullPointerException("event is null")).when(mockEncoder).encode(isNull());
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.subAppend(null));
//         assertEquals("event is null", thrown.getMessage());
//         verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), isNull());
//         RollingFileAppender<Object> spyAppender = spy(appender);
//         verify(spyAppender, never()).rollover();
//         assertLockReleased();
//     }
}