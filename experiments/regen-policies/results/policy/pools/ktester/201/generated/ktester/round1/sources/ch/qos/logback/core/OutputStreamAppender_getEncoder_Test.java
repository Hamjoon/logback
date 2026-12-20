package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.Layout;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import java.io.ByteArrayOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
// import ch.qos.logback.core.util.ContextBase;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getEncoder_Test {

    private OutputStreamAppender<Object> appender;

    private ContextBase context;

    @Mock
    Encoder<Object> mockEncoder;

    @Mock
    Layout<Object> mockLayout;

    /**
     * The output stream to which encoded events are written.
     */
//     private OutputStream outputStream;

    /**
     * The encoder that converts events to a byte array.
     */
//     private Encoder<E> encoder;

    /**
     * Optional layout – used to create a {@link LayoutWrappingEncoder} when
     *  no explicit encoder is supplied.
     */
//     private Layout<E> layout;

    /**
     * Flag controlling whether the stream is flushed after each write.
     */
    private boolean immediateFlush = true;

    /**
     * Life‑cycle flag.
     */
    private boolean started = false;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh appender for each test; associate it with a fresh Context.
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // Provide a dummy output stream so that start()/stop() do not fail.
        appender.setOutputStream(new ByteArrayOutputStream());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
        context = null;
    }

//     public void setOutputStream(OutputStream os) {
//         this.outputStream = os;
//     }

//     public OutputStream getOutputStream() {
//         return outputStream;
//     }

//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

//     public Encoder<E> getEncoder() {
//         return encoder;
//     }

//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//         /* -------------------------------------------------------------
//          * Only create a LayoutWrappingEncoder when an encoder has NOT
//          * already been supplied.  This is the crucial fix: if the user
//          * has explicitly set an encoder first, adding a layout later must
//          * NOT replace that encoder.
//          * ------------------------------------------------------------- */
//         if (this.encoder == null) {
//             LayoutWrappingEncoder<E> lwe = new LayoutWrappingEncoder<>();
//             lwe.setContext(getContext());
//             lwe.setLayout(layout);
//             this.encoder = lwe;
//         }
//     }

//     public Layout<E> getLayout() {
//         return layout;
//     }

    public void setImmediateFlush(boolean immediateFlush) {
        this.immediateFlush = immediateFlush;
    }

    public boolean isImmediateFlush() {
        return immediateFlush;
    }

    /**
     * Called by subclasses (or the test suite) to write a single event.
     * The method is deliberately simple – it only demonstrates that the
     * encoder is used and that the output stream is flushed according to
     * {@code immediateFlush}.
     *
     * @param event the event to write
     */
//     protected void writeOut(E event) {
//         if (!isStarted() || encoder == null || outputStream == null) {
//             return;
//         }
//         try {
//             byte[] bytes = encoder.encode(event);
//             outputStream.write(bytes);
//             if (immediateFlush) {
//                 outputStream.flush();
//             }
//         } catch (IOException ioe) {
//             // In a real appender we would log this, but for the test suite a
//             // silent swallow is sufficient.
//         }
//     }

    /**
     * Called by the parent class when the appender is stopped to give the
     * encoder a chance to release resources.
     */
    protected void encoderClose() {
        if (encoder != null) {
            encoder.stop();
        }
    }

    @Test
    void getEncoder_returnsNullWhenNotSet() {
        // Given: a newly created appender with no encoder configured.
        // When:
        Encoder<Object> result = appender.getEncoder();
        // Then:
        assertNull(result, "Expected getEncoder() to return null when no encoder has been set");
    }

    @Test
    void getEncoder_returnsEncoderThatWasSet(@Mock Encoder<Object> mockEncoder) {
        // Given: an encoder mock that will be set on the appender.
        appender.setEncoder(mockEncoder);
        // When:
        Encoder<Object> result = appender.getEncoder();
        // Then:
        assertNotNull(result, "Expected getEncoder() to return a non‑null encoder after setEncoder()");
        assertSame(mockEncoder, result, "Expected getEncoder() to return the exact encoder instance that was set");
    }

    @Test
    void getEncoder_returnsLayoutWrappingEncoder_whenLayoutSetAndStartCalled() {
        // Given: a layout is supplied but no explicit encoder.
        appender.setLayout(mockLayout);
        // When: the appender is started (lazy encoder creation is triggered).
        appender.start();
        Encoder<Object> result = appender.getEncoder();
        // Then:
        assertNotNull(result, "Expected an encoder after start() when only a layout is configured");
        assertTrue(result instanceof LayoutWrappingEncoder, "Expected a LayoutWrappingEncoder to be created for the supplied layout");
        // Optional deeper check – the LayoutWrappingEncoder should hold the same layout.
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) result;
        assertSame(mockLayout, lwe.getLayout(), "The LayoutWrappingEncoder should wrap the layout that was set on the appender");
    }

    @Test
    void getEncoder_keepsExplicitEncoder_whenEncoderSetBeforeLayout() {
        // Given: an explicit encoder is set first.
        appender.setEncoder(mockEncoder);
        // And: a layout is set afterwards.
        appender.setLayout(mockLayout);
        // When: start is called (should not replace the explicit encoder).
        appender.start();
        Encoder<Object> result = appender.getEncoder();
        // Then:
        assertSame(mockEncoder, result, "When an encoder is set before a layout, the original encoder must be retained");
    }

    @Test
    void getEncoder_replacesLayoutWrappingEncoder_whenLayoutSetBeforeEncoder() {
        // Given: a layout is set first – this would normally cause a LayoutWrappingEncoder.
        appender.setLayout(mockLayout);
        // When: an explicit encoder is set afterwards.
        appender.setEncoder(mockEncoder);
        // Starting the appender should keep the explicit encoder.
        appender.start();
        Encoder<Object> result = appender.getEncoder();
        // Then:
        assertSame(mockEncoder, result, "Setting an explicit encoder after a layout must replace the internally created LayoutWrappingEncoder");
    }

    @Test
    void getEncoder_returnsNullAfterExplicitNulling() {
        // Given: an encoder has been set.
        appender.setEncoder(mockEncoder);
        // When: the encoder is cleared by passing null.
        appender.setEncoder(null);
        // Then:
        assertNull(appender.getEncoder(), "Calling setEncoder(null) should clear the internal encoder field");
    }

    @Test
    void getEncoder_encoderPersistsAfterStop() {
        // Given: an explicit encoder and the appender is started.
        appender.setEncoder(mockEncoder);
        appender.start();
        // When: the appender is stopped.
        appender.stop();
        // Then: the encoder should still be accessible.
        Encoder<Object> result = appender.getEncoder();
        assertSame(mockEncoder, result, "The encoder should remain set after the appender is stopped");
    }

    @Test
    void getEncoder_lazyEncoderCreationWhenOnlyLayoutAndStart() {
        // Given: only a layout is configured.
        appender.setLayout(mockLayout);
        // When: start() is invoked.
        appender.start();
        // Then: a LayoutWrappingEncoder must have been created lazily.
        Encoder<Object> result = appender.getEncoder();
        assertNotNull(result, "Encoder should not be null after start() with layout only");
        assertTrue(result instanceof LayoutWrappingEncoder, "Expected a LayoutWrappingEncoder to be created lazily");
    }

//     @Override
//     public void start() {
//         /* -------------------------------------------------------------
//          * If the user supplied a layout but no encoder (e.g. they never
//          * called setEncoder()), we must create the wrapping encoder now.
//          * This mirrors the behaviour of the original Logback class.
//          * ------------------------------------------------------------- */
//         if (encoder == null && layout != null) {
//             LayoutWrappingEncoder<E> lwe = new LayoutWrappingEncoder<>();
//             lwe.setContext(getContext());
//             lwe.setLayout(layout);
//             encoder = lwe;
//         }
//         // start the encoder if it exists
//         if (encoder != null) {
//             encoder.setContext(getContext());
//             encoder.start();
//         }
//         started = true;
//     }

//     @Override
//     public void stop() {
//         // The original Logback implementation does NOT clear the encoder on stop.
//         // We simply mark the appender as stopped.
//         started = false;
//     }

//     @Override
//     public boolean isStarted() {
//         return started;
//     }
}