package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;

class EncoderBase_stop_Test {

    /**
     * Concrete instance used for the tests.
     */
    private EncoderBase<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of EncoderBase.
        encoder = new EncoderBase<String>() {

            // -----------------------------------------------------------------
            //  Required abstract methods from Encoder<E>
            // -----------------------------------------------------------------
            @Override
            public byte[] headerBytes() {
                // No header needed for the test.
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                // No footer needed for the test.
                return new byte[0];
            }

//             @Override
            public void doEncode(String event) throws IOException {
                // Encoding is irrelevant for these lifecycle tests.
            }

            /**
             * The {@code encode} method defined in {@link Encoder} must return a
             * {@code byte[]} . For the purpose of these tests the actual content is
             * unimportant, so we simply delegate to {@link #doEncode(String)} and
             * return an empty array.
             */
            @Override
//             public byte[] encode(String event) throws IOException {
                doEncode(event);
                return new byte[0];
            }
        };
        // By default we start the encoder so that most tests begin in a
        // "started" state. Individual tests can override this if needed.
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started before each test");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    @Test
    @DisplayName("stop() should set started flag to false")
    void stopShouldClearStartedFlag() {
        // When
        encoder.stop();
        // Then
        assertFalse(encoder.isStarted(), "Encoder should not be started after stop()");
    }

    @Test
    @DisplayName("stop() is idempotent when called multiple times")
    void stopIsIdempotent() {
        // First call – should clear the flag.
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should not be started after first stop()");
        // Second call – should remain false and not throw.
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should remain not started after repeated stop()");
    }

//     @Test
//     @DisplayName("stop() on a never‑started encoder leaves flag false and does not throw")
//     void stopWithoutPriorStartLeavesFlagFalse() {
//         // Arrange: create a fresh encoder that we do NOT start.
//         EncoderBase<String> freshEncoder = new EncoderBase<String>() {
// 
//             @Override
//             public byte[] headerBytes() {
//                 return new byte[0];
//             }
// 
//             @Override
//             public byte[] footerBytes() {
//                 return new byte[0];
//             }
// 
//             @Override
//             public void doEncode(String event) throws IOException {
//                 // No‑op for this test.
//             }
// 
//             @Override
//             public byte[] encode(String event) throws IOException {
//                 doEncode(event);
//                 return new byte[0];
//             }
//         };
//         // Verify pre‑condition.
//         assertFalse(freshEncoder.isStarted(), "Fresh encoder must be not started before invoking stop()");
//         // When: invoke stop() directly.
//         freshEncoder.stop();
//         // Then: flag must still be false and no exception should have been thrown.
//         assertFalse(freshEncoder.isStarted(), "Encoder should remain not started after stop() without prior start()");
//     }

    @Test
    @DisplayName("start() after stop() resets flag; subsequent stop() clears it again")
    void startAfterStopResetsFlagThenStopsAgain() {
        // First stop – clears the flag.
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should not be started after first stop()");
        // Start again – should set the flag to true.
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started after calling start() again");
        // Second stop – should clear the flag once more.
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should not be started after second stop()");
    }
}