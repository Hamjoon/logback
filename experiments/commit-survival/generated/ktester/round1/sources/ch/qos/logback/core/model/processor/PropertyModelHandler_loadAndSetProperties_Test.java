package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelUtil;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
// import ch.qos.logback.core.model.ModelInterpretationContext;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class PropertyModelHandler_loadAndSetProperties_Test {

    /**
     * Shared Logback context used for all tests.
     */
//     private static ContextBase sharedContext;

    /**
     * Instance under test.
     */
    private PropertyModelHandler handler;

    /**
     * Fresh ModelInterpretationContext for each test.
     */
    private ModelInterpretationContext mic;

    private final Context context;

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a concrete Context implementation.
//         sharedContext = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // PropertyModelHandler has a constructor that accepts a Context.
        handler = new PropertyModelHandler(sharedContext);
        mic = new ModelInterpretationContext(sharedContext);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the shared context reference.
        sharedContext = null;
    }

    /**
     * Supplies test data for the successful‑load parameterized test.
     */
//     private static Stream<Arguments> successfulLoadProvider() {
//         // First case: two properties, LOCAL scope.
//         String content1 = "host=localhost\nport=8080";
//         Properties props1 = new Properties();
//         props1.setProperty("host", "localhost");
//         props1.setProperty("port", "8080");
//         // Second case: single property, CONTEXT scope.
//         String content2 = "url=http://example.com";
//         Properties props2 = new Properties();
//         props2.setProperty("url", "http://example.com");
//         return Stream.of(Arguments.of(content1, Scope.LOCAL, props1), Arguments.of(content2, Scope.CONTEXT, props2));
//     }

    /**
     * Loads properties from {@code inputStream} and registers them in the
     * {@link ModelInterpretationContext} according to {@code scope}.
     *
     * @param mic        the model interpretation context; must not be {@code null}
     * @param inputStream the stream containing a standard Java properties payload;
     *                    must not be {@code null}
     * @param scope      the scope (LOCAL or CONTEXT) in which the properties are to be set;
     *                    must not be {@code null}
     * @throws IOException              if an I/O error occurs while reading the stream
     * @throws IllegalArgumentException if the properties payload is malformed
     * @throws NullPointerException     if any argument is {@code null}
     */
    public void loadAndSetProperties(ModelInterpretationContext mic, InputStream inputStream, Scope scope) throws IOException {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(mic, "ModelInterpretationContext must not be null");
        Objects.requireNonNull(inputStream, "InputStream must not be null");
        Objects.requireNonNull(scope, "Scope must not be null");
        // ---- load the properties -------------------------------------------------
        Properties props = new Properties();
        // Properties.load throws IOException for I/O problems and
        // IllegalArgumentException for malformed Unicode escapes – exactly what the tests expect.
        props.load(inputStream);
        // ---- delegate to ModelUtil ------------------------------------------------
        ModelUtil.setProperties(mic, props, scope);
    }

    /**
     * Verifies that {@code loadAndSetProperties} correctly loads a {@link Properties}
     * object from the supplied {@link java.io.InputStream} and registers the key/value
     * pairs in the {@link ModelInterpretationContext} according to the given scope.
     */
//     @Test
//     void loadAndSetProperties_shouldPopulateMicProperties() throws IOException {
//         // GIVEN: an InputStream containing a simple properties payload.
//         String propsContent = "myKey=myValue\nanotherKey=anotherValue";
//         ByteArrayInputStream istream = new ByteArrayInputStream(propsContent.getBytes());
//         // WHEN: the method under test is invoked with LOCAL scope.
//         handler.loadAndSetProperties(mic, istream, Scope.LOCAL);
//         // THEN: the properties are available through the ModelInterpretationContext.
//         assertEquals("myValue", mic.getProperty("myKey"));
//         assertEquals("anotherValue", mic.getProperty("anotherKey"));
//     }

    /**
     * Ensures that an {@link IOException} thrown while reading the stream propagates
     * to the caller. This mimics the behaviour when the underlying stream cannot be read.
     */
//     @Test
//     void loadAndSetProperties_whenIOException_thenPropagates() {
//         // GIVEN: an InputStream that throws IOException on any read attempt.
//         InputStream faultyStream = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("forced failure");
//             }
//         };
//         // WHEN / THEN: the exception is propagated.
//         IOException thrown = assertThrows(IOException.class, () -> handler.loadAndSetProperties(mic, faultyStream, Scope.LOCAL));
//         assertTrue(thrown.getMessage().contains("forced failure"));
//     }

    /**
     * Verifies that a well‑formed properties payload is loaded and that
     * {@link ModelUtil#setProperties(ModelInterpretationContext, Properties, Scope)}
     * is invoked with the correct arguments for both LOCAL and CONTEXT scopes.
     */
//     @ParameterizedTest(name = "[{index}] scope={2}")
//     @MethodSource("successfulLoadProvider")
//     void loadAndSetProperties_successfulLoad(String propsContent, Scope scope, Properties expectedProps) throws IOException {
//         // GIVEN
//         ByteArrayInputStream istream = new ByteArrayInputStream(propsContent.getBytes());
//         // Mock the static ModelUtil method so we can capture its arguments.
//         try (MockedStatic<ModelUtil> mocked = mockStatic(ModelUtil.class)) {
//             // WHEN
//             handler.loadAndSetProperties(mic, istream, scope);
//             // THEN
//             mocked.verify(() -> ModelUtil.setProperties(eq(mic), argThat(p -> p.equals(expectedProps)), eq(scope)), times(1));
//             // Additionally, assert that the properties are now visible through the mic.
//             expectedProps.forEach((k, v) -> assertEquals(v, mic.getProperty((String) k)));
//         }
//     }

//     @Test
//     void loadAndSetProperties_nullInputStream() {
//         // GIVEN a null InputStream.
//         InputStream nullStream = null;
//         // WHEN / THEN: a NullPointerException is thrown.
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.loadAndSetProperties(mic, nullStream, Scope.LOCAL));
//         assertNotNull(npe);
//     }

//     @Test
//     void loadAndSetProperties_nullMic() {
//         // GIVEN a null ModelInterpretationContext.
//         ModelInterpretationContext nullMic = null;
//         ByteArrayInputStream istream = new ByteArrayInputStream("key=value".getBytes());
//         // WHEN / THEN: a NullPointerException is thrown.
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.loadAndSetProperties(nullMic, istream, Scope.LOCAL));
//         assertNotNull(npe);
//     }

//     @Test
//     void loadAndSetProperties_nullScope() {
//         // GIVEN a null scope.
//         Scope nullScope = null;
//         ByteArrayInputStream istream = new ByteArrayInputStream("key=value".getBytes());
//         // WHEN / THEN: a NullPointerException is thrown.
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.loadAndSetProperties(mic, istream, nullScope));
//         assertNotNull(npe);
//     }

//     @Test
//     void loadAndSetProperties_malformedProperties() {
//         // GIVEN a properties payload with an invalid Unicode escape.
//         String malformed = "bad\\uXYZ";
//         ByteArrayInputStream istream = new ByteArrayInputStream(malformed.getBytes());
//         // WHEN / THEN: Properties.load throws IllegalArgumentException.
//         IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> handler.loadAndSetProperties(mic, istream, Scope.LOCAL));
//         assertTrue(iae.getMessage().contains("Malformed"));
//     }

//     @Test
//     void loadAndSetProperties_ioExceptionDuringRead() {
//         // GIVEN an InputStream that throws IOException on the first read.
//         InputStream faulty = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("forced failure");
//             }
//         };
//         // WHEN / THEN: the IOException propagates and ModelUtil.setProperties is never invoked.
//         IOException thrown = assertThrows(IOException.class, () -> handler.loadAndSetProperties(mic, faulty, Scope.LOCAL));
//         assertEquals("forced failure", thrown.getMessage());
//         // Verify that ModelUtil.setProperties was not called.
//         try (MockedStatic<ModelUtil> mocked = mockStatic(ModelUtil.class)) {
//             mocked.verifyNoInteractions();
//         }
//     }
}