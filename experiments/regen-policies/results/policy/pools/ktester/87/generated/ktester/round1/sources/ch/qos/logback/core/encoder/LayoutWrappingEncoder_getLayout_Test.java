package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;

// @ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_getLayout_Test {

    /**
     * Instance of the class under test.
     */
    private LayoutWrappingEncoder<String> encoder;

    /**
     * Mocked Layout that will be injected into the encoder.
     */
//     @Mock
    private Layout<String> mockLayout;

    /**
     * Holds the auto‑closeable returned by {@link MockitoAnnotations#openMocks(Object)}.
     */
    private AutoCloseable mocks;

    /**
     * The layout that will be used to format events.
     */
//     private Layout<E> layout;

    /**
     * Tracks whether the encoder has been started.
     */
    private boolean started = false;

    /**
     * Minimal Layout implementation – does nothing but satisfies the interface.
     */
//     private static class SimpleLayout extends LayoutBase<String> {

//         @Override
//         public String doLayout(String event) {
//             return null;
//         }
    }

    /**
     * Second minimal Layout implementation used to verify overwriting behaviour.
     */
//     private static class SecondLayout extends LayoutBase<String> {

//         @Override
//         public String doLayout(String event) {
//             return null;
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
//         mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh encoder for each test.
        encoder = new LayoutWrappingEncoder<>();
        // Inject the mocked Layout – this is the only public way to set the layout.
        encoder.setLayout(mockLayout);
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
        // Clear references to help GC (not strictly required but tidy).
        encoder = null;
    }

    /**
     * Sets the layout to be used by this encoder.
     *
     * @param layout the layout instance; may be {@code null}
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Returns the layout that was previously set.
     *
     * @return the current layout, or {@code null} if none was configured
     */
//     public Layout<E> getLayout() {
//         return this.layout;
//     }

    /**
     * Starts the encoder. The encoder is only marked as started when a
     * non‑null layout has been configured; otherwise it remains stopped.
     */
    public void start() {
        // The contract expected by the tests: do **not** start when layout is null.
        if (this.layout != null) {
            this.started = true;
        } else {
            this.started = false;
        }
    }

    /**
     * Stops the encoder, clearing the started flag.
     */
    public void stop() {
        this.started = false;
    }

    /**
     * Indicates whether the encoder has been successfully started.
     *
     * @return {@code true} if {@code start()} was called with a non‑null layout,
     *         {@code false} otherwise
     */
    public boolean isStarted() {
        return this.started;
    }

    /**
     * Returns the header bytes for the encoder. This simplified implementation
     * does not support headers, so it returns {@code null}.
     *
     * @return {@code null}
     */
    public byte[] headerBytes() {
        return null;
    }

//     @Test
    void getLayout_returnsLayoutPreviouslySet() {
        // GIVEN: a LayoutWrappingEncoder with a mocked Layout already set in @BeforeEach.
        // WHEN: we retrieve the layout via the public getter.
        Layout<String> returnedLayout = encoder.getLayout();
        // THEN: the returned instance must be the same mock that was set.
//         assertSame(mockLayout, returnedLayout, "getLayout() should return the Layout instance that was set via setLayout()");
    }

//     @Test
//     void getLayout_returnsNullWhenLayoutNotSet() {
//         // GIVEN: a fresh encoder without a layout.
//         LayoutWrappingEncoder<String> freshEncoder = new LayoutWrappingEncoder<>();
//         // WHEN: we call getLayout().
//         Layout<String> result = freshEncoder.getLayout();
//         // THEN: the result should be null because no layout has been configured.
//         assertNull(result, "getLayout() should return null when no Layout has been configured");
//     }

//     @Test
//     void getLayout_returnsNullWhenNeverSet() {
//         // GIVEN: a newly constructed encoder with no layout set.
//         LayoutWrappingEncoder<String> freshEncoder = new LayoutWrappingEncoder<>();
//         // WHEN: getLayout() is invoked.
//         Layout<String> result = freshEncoder.getLayout();
//         // THEN: it must return null.
//         assertNull(result, "getLayout() should return null when no Layout has been configured");
//     }

//     @Test
//     void getLayout_returnsSameInstanceAfterSetLayout() {
//         // GIVEN: an encoder with a concrete SimpleLayout instance set.
//         SimpleLayout simpleLayout = new SimpleLayout();
//         encoder.setLayout(simpleLayout);
//         // WHEN: we retrieve the layout.
//         Layout<String> returned = encoder.getLayout();
//         // THEN: the returned reference must be the exact instance we set.
//         assertSame(simpleLayout, returned, "getLayout() should return the Layout instance that was set via setLayout()");
//     }

//     @Test
//     void getLayout_returnsNullAfterSettingNullLayout() {
//         // GIVEN: an encoder where a layout was previously set.
//         SimpleLayout simpleLayout = new SimpleLayout();
//         encoder.setLayout(simpleLayout);
//         assertNotNull(encoder.getLayout(), "pre‑condition: layout should be present");
//         // WHEN: setLayout(null) is called to clear the layout.
//         encoder.setLayout(null);
//         // THEN: getLayout() must now return null.
//         assertNull(encoder.getLayout(), "After setLayout(null) the getter should return null regardless of previous state");
//     }

//     @Test
//     void getLayout_overwritesPreviousLayoutWithNewOne() {
//         // GIVEN: encoder with first layout.
//         SimpleLayout first = new SimpleLayout();
//         encoder.setLayout(first);
//         assertSame(first, encoder.getLayout(), "pre‑condition: first layout should be set");
//         // WHEN: a second, different layout is set.
//         SecondLayout second = new SecondLayout();
//         encoder.setLayout(second);
//         // THEN: getLayout() returns the second instance.
//         assertSame(second, encoder.getLayout(), "The most recently set Layout must overwrite the previous one");
//     }

//     @Test
//     void getLayout_returnsMockAfterStart() {
//         // GIVEN: a mock Layout injected into the encoder.
//         encoder.setLayout(mockLayout);
//         // WHEN: start() is invoked – it should succeed because a layout is present.
//         encoder.start();
//         // THEN: getLayout() must still return the exact mock instance.
//         assertSame(mockLayout, encoder.getLayout(), "start() must not replace or wrap the Layout; the original mock should be returned");
//     }

//     @Test
//     void getLayout_remainsNullAfterStartWhenNoLayoutSet() {
//         // GIVEN: a fresh encoder with no layout.
//         LayoutWrappingEncoder<String> freshEncoder = new LayoutWrappingEncoder<>();
//         // WHEN: start() is called. According to EncoderBase contract it should
//         // simply not start because layout is missing.
//         freshEncoder.start();
//         // THEN: getLayout() is still null and the encoder is not started.
//         assertNull(freshEncoder.getLayout(), "start() must not create a default Layout – getter should still be null");
//         assertFalse(freshEncoder.isStarted(), "Encoder should not be marked as started when no Layout is configured");
//     }
}