package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncoderBase_isStarted_Test {

    // -----------------------------------------------------------------------
    private TestEncoder encoder;

    /**
     * Minimal concrete subclass of {@link EncoderBase} that simply toggles the
     * {@code started} flag in {@code start()} and {@code stop()}.
     */
//     private static class TestEncoder extends EncoderBase<String> {

        @Override
        public void start() {
            // The protected field {@code started} is accessible here.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

//         @Override
//         protected void doEncode(String event) {
//             // No‑op – not needed for the isStarted() tests.
//         }

//         @Override
//         public void close() {
//             // No‑op – not needed for the isStarted() tests.
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    /**
     * Subclass that overrides {@code start()} but does **not** change the
     * {@code started} flag (i.e., does not set it).
     */
//     private static class NoSuperStartEncoder extends EncoderBase<String> {

        @Override
        public void start() {
            // Intentionally left blank – does not affect 'started'.
        }

        // Inherit the default {@code stop()} implementation from {@link EncoderBase}
        // (which simply clears the flag).
//         @Override
//         protected void doEncode(String event) {
//             // No‑op.
//         }

//         @Override
//         public void close() {
//             // No‑op.
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    /**
     * Subclass that implements {@code start()} and explicitly sets the
     * {@code started} flag to {@code true}. This mimics a correct implementation
     * that respects the parent contract.
     */
//     private static class SuperStartEncoder extends EncoderBase<String> {

        @Override
        public void start() {
            // Correct implementation – set the flag.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

//         @Override
//         protected void doEncode(String event) {
//             // No‑op.
//         }

//         @Override
//         public void close() {
//             // No‑op.
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    /**
     * Subclass that overrides {@code stop()} without delegating to the
     * parent implementation, therefore the {@code started} flag is never cleared.
     */
//     private static class NoSuperStopEncoder extends EncoderBase<String> {

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            // Intentionally does NOT reset 'started'.
        }

//         @Override
//         protected void doEncode(String event) {
//             // No‑op.
//         }

//         @Override
//         public void close() {
//             // No‑op.
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the test intent explicit.
        encoder = null;
    }

    // -----------------------------------------------------------------------
    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // given – a newly created encoder (handled in @BeforeEach)
        // when
        boolean result = encoder.isStarted();
        // then
        assertFalse(result, "A freshly instantiated encoder must not be started");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // given – a fresh encoder
        // when
        encoder.start();
        // then
        assertTrue(encoder.isStarted(), "Encoder should report started after start() is called");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // given – ensure it is started first
        encoder.start();
        // when
        encoder.stop();
        // then
        assertFalse(encoder.isStarted(), "Encoder should report not started after stop() is called");
    }

    @Test
    void repeatedStart_ShouldKeepStartedTrue() {
        // given – a fresh encoder
        encoder.start();
        // second start – should be idempotent
        encoder.start();
        // then
        assertTrue(encoder.isStarted(), "Calling start() multiple times must keep the encoder in started state");
    }

    @Test
    void stopAfterMultipleStarts_ShouldResetStarted() {
        // given
        encoder.start();
        // multiple starts
        encoder.start();
        // when
        encoder.stop();
        // then
        assertFalse(encoder.isStarted(), "Calling stop() after multiple starts must reset the started flag");
    }

    @Test
    void stopWithoutPriorStart_ShouldRemainFalse() {
        // given – a fresh encoder (not started)
        // when
        encoder.stop();
        // then
        assertFalse(encoder.isStarted(), "Calling stop() on a never‑started encoder must leave it not started");
    }

    @Test
    void multipleStopCalls_ShouldRemainFalse() {
        // given
        encoder.start();
        // first stop
        encoder.stop();
        // when
        // second stop – should have no effect
        encoder.stop();
        // then
        assertFalse(encoder.isStarted(), "After a normal start() followed by two stop() calls, the encoder must stay not started");
    }

    @Test
    void startStopStart_Toggle_ShouldEndStarted() {
        // given
        encoder.start();
        encoder.stop();
        // when
        encoder.start();
        // then
        assertTrue(encoder.isStarted(), "After start‑stop‑start sequence the encoder must be in started state");
    }

//     @Test
//     void subclassWithoutSuperStart_ShouldReportNotStarted() {
//         // given – a subclass that overrides start() but does not set the flag
//         encoder = new NoSuperStartEncoder();
//         // when
//         encoder.start();
//         // then
//         assertFalse(encoder.isStarted(), "A subclass that does not modify the protected 'started' flag must report not started");
//     }

//     @Test
//     void subclassCallingSuperStart_ShouldReportStarted() {
//         // given – a subclass that correctly sets the flag in start()
//         encoder = new SuperStartEncoder();
//         // when
//         encoder.start();
//         // then
//         assertTrue(encoder.isStarted(), "A subclass that sets the flag in start() must report started");
//     }

//     @Test
//     void subclassStopWithoutSuper_ShouldKeepStartedTrue() {
//         // given – a subclass that overrides stop() without resetting the flag
//         encoder = new NoSuperStopEncoder();
//         // puts the encoder into started state
//         encoder.start();
//         // when
//         // custom stop does nothing
//         encoder.stop();
//         // then
//         assertTrue(encoder.isStarted(), "When stop() does not reset the flag, the encoder must remain started");
//     }

//     @Test
//     void repeatedStartAfterCustomStop_ShouldStayStarted() {
//         // given – the same NoSuperStopEncoder used above
//         encoder = new NoSuperStopEncoder();
//         // first start
//         encoder.start();
//         // custom stop – no effect
//         encoder.stop();
//         // when
//         // second start
//         encoder.start();
//         // then
//         assertTrue(encoder.isStarted(), "After start‑stop (no‑op)‑start the encoder must be started");
//     }
}