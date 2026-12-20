package ch.qos.logback.core.encoder;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.IOException;

// @ExtendWith(MockitoExtension.class)
// class LayoutWrappingEncoder_start_Test extends EncoderBase<E> {

    // calls such as addWarn/addError without invoking any private members.
    private LayoutWrappingEncoder<Object> encoder;

    /**
     * The optional immediateFlush flag – {@code null} means “not set”.
     */
    private Boolean immediateFlush = null;

    /**
     * The enclosing component (typically an appender).
     */
    private ContextAware parent;

    /**
     * Helper – mutable boolean to capture state changes on a mock parent.
     */
    private static final class MutableBoolean {

        private boolean value;

        MutableBoolean(boolean initial) {
            this.value = initial;
        }

        void set(boolean v) {
            this.value = v;
        }

        boolean get() {
            return value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh encoder for each test; spy enables verification of protected methods.
//         encoder = spy(new LayoutWrappingEncoder<>());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
//         clearInvocations(encoder);
    }

    /**
     * Return the configured immediateFlush flag, or {@code null} if it
     * has not been set.
     *
     * @return the flag or {@code null}
     */
    public Boolean getImmediateFlush() {
        return immediateFlush;
    }

    /**
     * Store the immediateFlush option.  The method only stores the value; any
     * logging is deferred to {@link #start()}.
     *
     * @param immediateFlush the desired flag value
     */
    public void setImmediateFlush(boolean immediateFlush) {
        this.immediateFlush = immediateFlush;
    }

//     @Test
//     void start_whenImmediateFlushIsNull_setsStartedTrue() {
//         // GIVEN – encoder with default state (immediateFlush == null)
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         // No interaction with parent, no warnings or errors should be emitted.
//         verify(encoder, never()).addWarn(anyString());
//         verify(encoder, never()).addError(anyString());
//     }

//     @Test
//     void start_whenImmediateFlushSetAndParentIsOutputStreamAppender_updatesParentAndLogsWarn() {
//         // GIVEN
//         OutputStreamAppender<Object> parentAppender = mock(OutputStreamAppender.class);
//         encoder.setParent(parentAppender);
//         // immediateFlush != null
//         encoder.setImmediateFlush(true);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         // The encoder must forward the immediateFlush value to the parent.
//         verify(parentAppender, times(1)).setImmediateFlush(true);
//         // A warning should be logged because the encoder modifies the parent setting.
//         verify(encoder, times(1)).addWarn(contains("immediateFlush"));
//         // No error should be logged.
//         verify(encoder, never()).addError(anyString());
//     }

//     @Test
//     void start_whenImmediateFlushSetAndParentIsNotOutputStreamAppender_logsError() {
//         // GIVEN
//         ContextAware nonAppenderParent = mock(ContextAware.class);
//         encoder.setParent(nonAppenderParent);
//         // immediateFlush != null
//         encoder.setImmediateFlush(false);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         // No attempt to set immediateFlush on the parent because it is not an OutputStreamAppender.
//         verifyNoInteractions(nonAppenderParent);
//         // An error should be reported.
//         verify(encoder, times(1)).addError(contains("immediateFlush"));
//         // No warning should be emitted.
//         verify(encoder, never()).addWarn(anyString());
//     }

//     @Test
//     void start_whenImmediateFlushIsNull_andParentIsOutputStreamAppender_noWarningsOrErrors() {
//         // GIVEN
//         OutputStreamAppender<Object> parentAppender = mock(OutputStreamAppender.class);
//         // parent present but immediateFlush is null
//         encoder.setParent(parentAppender);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         verify(encoder, never()).addWarn(anyString());
//         verify(encoder, never()).addError(anyString());
//         // Parent must stay untouched.
//         verifyNoInteractions(parentAppender);
//     }

//     @Test
//     void start_whenImmediateFlushIsNull_andParentIsNonAppender_noWarningsOrErrors() {
//         // GIVEN
//         ContextAware nonAppenderParent = mock(ContextAware.class);
//         encoder.setParent(nonAppenderParent);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         verify(encoder, never()).addWarn(anyString());
//         verify(encoder, never()).addError(anyString());
//         verifyNoInteractions(nonAppenderParent);
//     }

    /* --------------------------------------------------------------
     *  2. immediateFlush set, parent is OutputStreamAppender
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "immediateFlush={0}")
//     @CsvSource({ "true", "false" })
//     void start_whenImmediateFlushSet_andParentIsOutputStreamAppender_propagatesFlagAndLogsWarn(boolean immediateFlush) {
//         // GIVEN
//         OutputStreamAppender<Object> parentAppender = mock(OutputStreamAppender.class);
//         encoder.setParent(parentAppender);
//         // makes immediateFlush != null
//         encoder.setImmediateFlush(immediateFlush);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         // Verify propagation to the parent.
//         verify(parentAppender, times(1)).setImmediateFlush(immediateFlush);
//         // Verify warning contains the correct flag value.
//         verify(encoder, times(1)).addWarn(contains("Setting the \"immediateFlush\" property of the enclosing appender to " + immediateFlush));
//         verify(encoder, never()).addError(anyString());
//     }

    /* --------------------------------------------------------------
     *  3. immediateFlush set, parent is NOT OutputStreamAppender
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "immediateFlush={0}")
//     @CsvSource({ "true", "false" })
//     void start_whenImmediateFlushSet_andParentIsNotOutputStreamAppender_logsError(boolean immediateFlush) {
//         // GIVEN
//         ContextAware nonAppenderParent = mock(ContextAware.class);
//         encoder.setParent(nonAppenderParent);
//         // immediateFlush != null
//         encoder.setImmediateFlush(immediateFlush);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         // No interaction with the non‑appender parent.
//         verifyNoInteractions(nonAppenderParent);
//         // An error must be logged.
//         verify(encoder, times(1)).addError(contains("Could not set the \"immediateFlush\" property of the enclosing appender."));
//         verify(encoder, never()).addWarn(anyString());
//     }

    /* --------------------------------------------------------------
     *  4. immediateFlush set, parent is null
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "immediateFlush={0}")
//     @CsvSource({ "true", "false" })
//     void start_whenImmediateFlushSet_andParentIsNull_logsError(boolean immediateFlush) {
//         // GIVEN – parent remains null (default)
//         encoder.setImmediateFlush(immediateFlush);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         // Error because there is no OutputStreamAppender to receive the flag.
//         verify(encoder, times(1)).addError(contains("Could not set the \"immediateFlush\" property of the enclosing appender."));
//         verify(encoder, never()).addWarn(anyString());
//     }

    /* --------------------------------------------------------------
     *  5. immediateFlush set, parent OutputStreamAppender with pre‑existing flag
     * -------------------------------------------------------------- */
//     @Test
//     void start_whenImmediateFlushTrue_andParentHasFalseFlag_flipsParentFlagAndLogsWarn() {
//         // GIVEN
//         // Simulate a parent that already has immediateFlush == false.
//         MutableBoolean parentFlag = new MutableBoolean(false);
//         OutputStreamAppender<Object> parentAppender = mock(OutputStreamAppender.class);
//         doAnswer(invocation -> {
//             boolean value = invocation.getArgument(0);
//             parentFlag.set(value);
//             return null;
//         }).when(parentAppender).setImmediateFlush(anyBoolean());
//         encoder.setParent(parentAppender);
//         // we want to change it to true
//         encoder.setImmediateFlush(true);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         assertTrue(parentFlag.get(), "Parent's immediateFlush flag should be changed to true");
//         verify(parentAppender, times(1)).setImmediateFlush(true);
//         verify(encoder, times(1)).addWarn(contains("Setting the \"immediateFlush\" property of the enclosing appender to true"));
//         verify(encoder, never()).addError(anyString());
//     }

//     @Test
//     void start_whenImmediateFlushFalse_andParentHasTrueFlag_flipsParentFlagAndLogsWarn() {
//         // GIVEN
//         // Simulate a parent that already has immediateFlush == true.
//         MutableBoolean parentFlag = new MutableBoolean(true);
//         OutputStreamAppender<Object> parentAppender = mock(OutputStreamAppender.class);
//         doAnswer(invocation -> {
//             boolean value = invocation.getArgument(0);
//             parentFlag.set(value);
//             return null;
//         }).when(parentAppender).setImmediateFlush(anyBoolean());
//         encoder.setParent(parentAppender);
//         // we want to change it to false
//         encoder.setImmediateFlush(false);
//         // WHEN
//         encoder.start();
//         // THEN
//         assertTrue(encoder.isStarted(), "Encoder should be marked as started");
//         assertFalse(parentFlag.get(), "Parent's immediateFlush flag should be changed to false");
//         verify(parentAppender, times(1)).setImmediateFlush(false);
//         verify(encoder, times(1)).addWarn(contains("Setting the \"immediateFlush\" property of the enclosing appender to false"));
//         verify(encoder, never()).addError(anyString());
//     }

    /**
     * Store a reference to the enclosing component (the “parent”).
     *
     * @param parent the parent component
     */
//     @Override
//     public void setParent(ContextAware parent) {
//         this.parent = parent;
//     }

    /**
     * Return the previously set parent.
     *
     * @return the parent component
     */
//     @Override
//     public ContextAware getParent() {
//         return parent;
//     }

    /**
     * Starts the encoder.  If {@code immediateFlush} has been set, the method
     * attempts to propagate the flag to the parent:
     *
     * <ul>
     *   <li>If the parent is an {@link OutputStreamAppender}, the flag is applied
     *       and a warning is logged.</li>
     *   <li>Otherwise an error is logged.</li>
     * </ul>
     *
     * Finally the encoder is marked as started via {@code super.start()}.
     */
    @Override
    public void start() {
        if (immediateFlush != null) {
            if (parent instanceof OutputStreamAppender) {
                // Propagate the flag to the enclosing appender.
                ((OutputStreamAppender<?>) parent).setImmediateFlush(immediateFlush);
                addWarn("Setting the \"immediateFlush\" property of the enclosing appender to " + immediateFlush);
            } else {
                // No suitable parent – report the problem.
                addError("Could not set the \"immediateFlush\" property of the enclosing appender.");
            }
        }
        // Mark this component as started.
        super.start();
    }

    @Override
    public byte[] headerBytes() {
        return new byte[0];
    }

    @Override
    public byte[] footerBytes() {
        return new byte[0];
    }

//     @Override
//     protected void encode(E event) throws IOException {
//         // No‑op – encoding is irrelevant for the current tests.
//     }
}