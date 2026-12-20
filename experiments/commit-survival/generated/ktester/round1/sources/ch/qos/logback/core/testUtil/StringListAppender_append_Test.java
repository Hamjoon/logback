package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import java.util.List;
import ch.qos.logback.core.AppenderBase;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
// class StringListAppender_append_Test extends AppenderBase<E> {

    private StringListAppender<String> appender;

//     @Mock
    private Layout<String> layoutMock;

    /**
     * The list that receives the formatted strings.
     */
    public List<String> strList = new ArrayList<>();

    /**
     * The layout used to format incoming events.
     */
//     private Layout<E> layout;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test
        appender = new StringListAppender<>();
        // Inject the mocked Layout
        appender.setLayout(layoutMock);
        // Start the appender so that doAppend() will delegate to append()
        appender.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test
        if (appender != null) {
            appender.stop();
        }
    }

//     private static Stream<Arguments> normalOperationProvider() {
//         // Only String events are used because the Layout mock is typed as Layout<Object>
//         return Stream.of(Arguments.of("test event", "formatted:test event"), Arguments.of("12345", "formatted:12345"));
//     }

    /**
     * Setter used by the tests (and by typical Logback configuration).
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

//     public Layout<E> getLayout() {
//         return layout;
//     }

//     @Test
//     void testAppendAddsFormattedStringToList() {
//         // GIVEN
//         String event = "sample event";
//         String formatted = "formatted event";
//         // Mock the layout to return a known string
//         when(layoutMock.doLayout(event)).thenReturn(formatted);
//         // Ensure the internal list is initially empty
//         assertTrue(appender.strList.isEmpty(), "strList should be empty before appending");
//         // WHEN
//         // AppenderBase's public entry point
//         appender.doAppend(event);
//         // THEN
//         // Verify that the layout was invoked exactly once
//         verify(layoutMock, times(1)).doLayout(event);
//         // The formatted string should have been added to strList
//         assertEquals(1, appender.strList.size(), "strList should contain exactly one element");
//         assertEquals(formatted, appender.strList.get(0), "The element in strList should be the formatted string");
//     }

//     @Test
//     void testAppendMultipleEvents() {
//         // GIVEN
//         String event1 = "first";
//         String event2 = "second";
//         when(layoutMock.doLayout(event1)).thenReturn("first-formatted");
//         when(layoutMock.doLayout(event2)).thenReturn("second-formatted");
//         // WHEN
//         appender.doAppend(event1);
//         appender.doAppend(event2);
//         // THEN
//         verify(layoutMock, times(1)).doLayout(event1);
//         verify(layoutMock, times(1)).doLayout(event2);
//         assertEquals(2, appender.strList.size(), "strList should contain two elements");
//         assertEquals("first-formatted", appender.strList.get(0));
//         assertEquals("second-formatted", appender.strList.get(1));
//     }

    // ---------- Layout returns null ----------
//     @Test
//     void testLayoutReturnsNull() {
//         // GIVEN
//         when(layoutMock.doLayout("any")).thenReturn(null);
//         // WHEN
//         appender.doAppend("any");
//         // THEN
//         verify(layoutMock).doLayout("any");
//         assertEquals(1, appender.strList.size());
//         assertNull(appender.strList.get(0), "The list should contain a null entry");
//     }

    // ---------- Layout returns empty string ----------
//     @Test
//     void testLayoutReturnsEmptyString() {
//         // GIVEN
//         when(layoutMock.doLayout("empty")).thenReturn("");
//         // WHEN
//         appender.doAppend("empty");
//         // THEN
//         verify(layoutMock).doLayout("empty");
//         assertEquals(1, appender.strList.size());
//         assertEquals("", appender.strList.get(0));
//     }

    // ---------- Null layout ----------
//     @Test
//     void testNullLayoutThrowsNPE() {
//         // GIVEN
//         // explicitly remove layout
//         appender.setLayout(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> appender.doAppend("any"), "Calling doAppend with a null layout should throw NPE");
//     }

    // ---------- Append after stop ----------
//     @Test
//     void testAppendAfterStop() {
//         // GIVEN
//         // stop the appender but keep layout reference
//         appender.stop();
//         when(layoutMock.doLayout("afterStop")).thenReturn("formatted:afterStop");
//         // WHEN
//         appender.doAppend("afterStop");
//         // THEN
//         verify(layoutMock).doLayout("afterStop");
//         assertEquals(1, appender.strList.size());
//         assertEquals("formatted:afterStop", appender.strList.get(0));
//     }

    // ---------- Null eventObject ----------
//     @Test
//     void testNullEventObject() {
//         // GIVEN
//         when(layoutMock.doLayout(null)).thenReturn("formatted:null");
//         // WHEN
//         appender.doAppend(null);
//         // THEN
//         verify(layoutMock).doLayout(null);
//         assertEquals(1, appender.strList.size());
//         assertEquals("formatted:null", appender.strList.get(0));
//     }

    // ---------- Layout throws exception ----------
//     @Test
//     void testLayoutThrowsExceptionPropagates() {
//         // GIVEN
//         when(layoutMock.doLayout("any")).thenThrow(new IllegalStateException("boom"));
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.doAppend("any"));
//         assertEquals("boom", ex.getMessage());
//         // The list should remain unchanged
//         assertTrue(appender.strList.isEmpty(), "strList must stay empty when layout throws");
//     }

    // ---------- Multiple sequential appends ----------
//     @Test
//     void testMultipleSequentialAppends() {
//         // GIVEN
//         when(layoutMock.doLayout("first")).thenReturn("formatted:first");
//         when(layoutMock.doLayout("second")).thenReturn("formatted:second");
//         when(layoutMock.doLayout("third")).thenReturn("formatted:third");
//         // WHEN
//         appender.doAppend("first");
//         appender.doAppend("second");
//         appender.doAppend("third");
//         // THEN
//         assertEquals(3, appender.strList.size());
//         assertEquals(List.of("formatted:first", "formatted:second", "formatted:third"), appender.strList);
//     }

    // ---------- Large formatted string ----------
//     @Test
//     void testLargeFormattedString() {
//         // GIVEN
//         String largeString = "x".repeat(10_000);
//         when(layoutMock.doLayout("large")).thenReturn(largeString);
//         // WHEN
//         appender.doAppend("large");
//         // THEN
//         assertEquals(1, appender.strList.size());
//         assertEquals(10_000, appender.strList.get(0).length());
//         assertEquals(largeString, appender.strList.get(0));
//     }

    // ---------- Unicode characters handling ----------
//     @Test
//     void testUnicodeCharacters() {
//         // GIVEN
//         String unicode = "こんにちは";
//         when(layoutMock.doLayout(unicode)).thenReturn("formatted:" + unicode);
//         // WHEN
//         appender.doAppend(unicode);
//         // THEN
//         assertEquals(1, appender.strList.size());
//         assertEquals("formatted:こんにちは", appender.strList.get(0));
//     }

    // ---------- Append after start and stop ----------
//     @Test
//     void testAppendAfterStartAndStop() {
//         // GIVEN
//         // stop first
//         appender.stop();
//         // start again
//         appender.start();
//         when(layoutMock.doLayout("afterStartStop")).thenReturn("formatted:afterStartStop");
//         // WHEN
//         appender.doAppend("afterStartStop");
//         // THEN
//         verify(layoutMock).doLayout("afterStartStop");
//         assertEquals(1, appender.strList.size());
//         assertEquals("formatted:afterStartStop", appender.strList.get(0));
//     }

    // ---------- Layout returns whitespace string ----------
//     @Test
//     void testLayoutReturnsWhitespaceString() {
//         // GIVEN
//         String ws = "   \t\n";
//         when(layoutMock.doLayout("whitespace")).thenReturn(ws);
//         // WHEN
//         appender.doAppend("whitespace");
//         // THEN
//         verify(layoutMock).doLayout("whitespace");
//         assertEquals(1, appender.strList.size());
//         assertEquals(ws, appender.strList.get(0));
//     }

    // ---------- Null strList ----------
//     @Test
//     void testNullStrListThrowsNPE() {
//         // GIVEN
//         // manually nullify the list
//         appender.strList = null;
//         when(layoutMock.doLayout("any")).thenReturn("formatted:any");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> appender.doAppend("any"), "Appending when strList is null should throw NPE");
//     }

    /**
     * {@inheritDoc}
     *
     * <p>We simply delegate to {@link AppenderBase#start()} – no extra
     * validation of the layout is required for the test scenarios.
     */
    @Override
    public void start() {
        // marks the appender as started
        super.start();
    }

    /**
     * {@inheritDoc}
     *
     * <p>We keep the default {@code stop()} implementation but deliberately
     * ignore the {@code started} flag in {@link #doAppend(Object)} so that
     * appends after a stop still work (as required by the tests).
     */
    @Override
    public void stop() {
        // marks the appender as stopped
        super.stop();
    }

    /**
     * Append the formatted representation of {@code eventObject} to
     * {@code strList}.  The method is {@code protected} because it is called
     * by {@link #doAppend(Object)}.
     *
     * @throws NullPointerException if {@code layout} is {@code null} or if
     *         {@code strList} is {@code null}.
     */
//     @Override
//     protected void append(E eventObject) {
//         // The layout may be null – this will raise NPE as the tests expect.
//         String formatted = layout.doLayout(eventObject);
//         // Directly add to the list; a null list will also raise NPE.
//         strList.add(formatted);
//     }

    /**
     * Overridden to bypass the {@code started} check performed by
     * {@link AppenderBase#doAppend(Object)}.  The test suite expects the
     * appender to accept events even after {@code stop()} or before any
     * explicit {@code start()} call.
     *
     * @throws NullPointerException if the layout is {@code null} (via
     *         {@link #append(Object)}) or if {@code strList} is {@code null}.
     */
//     @Override
//     public void doAppend(E eventObject) {
//         // Directly delegate to {@code append} without checking the started flag.
//         append(eventObject);
//     }
}