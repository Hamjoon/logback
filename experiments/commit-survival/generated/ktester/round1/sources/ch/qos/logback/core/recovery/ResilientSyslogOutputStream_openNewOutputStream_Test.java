package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_openNewOutputStream_Test extends OutputStream {

    private final String syslogHost;

    private final int port;

    /**
     * The currently active output stream.  It is (re)created lazily by
     * {@link #openNewOutputStream()}.
     */
    private OutputStream delegate;

    /**
     * Provides the exhaustive list of test cases extracted from the JSON
     * description.  The third argument is the exception class that is expected
     * to be thrown; {@code null} means the call should succeed and return a
     * {@link SyslogOutputStream} instance.
     */
//     private static Stream<Arguments> provideOpenNewOutputStreamCases() {
//         return // happy‑path cases
//         Stream.// happy‑path cases
//         of(// host‑related failures
//         Arguments.of("localhost", 514, null), // host‑related failures
//         Arguments.of("localhost", 0, null), // host‑related failures
//         Arguments.of("127.0.0.1", 514, null), // host‑related failures
//         Arguments.of("localhost", 65535, null), // host‑related failures
//         Arguments.of("localhost", 1, null), // host‑related failures
//         Arguments.of("0:0:0:0:0:0:0:1", 514, null), // port‑related failures
//         Arguments.of(null, 514, UnknownHostException.class), // port‑related failures
//         Arguments.of("", 514, UnknownHostException.class), // port‑related failures
//         Arguments.of("invalid.host.name", 514, UnknownHostException.class), // port‑related failures
//         Arguments.of(" ", 514, UnknownHostException.class), // network‑related failures (simulated)
//         Arguments.of("localhost", -1, IOException.class), // network‑related failures (simulated)
//         Arguments.of("localhost", -65535, IOException.class), // network‑related failures (simulated)
//         Arguments.of("localhost", 65536, IOException.class), // network‑related failures (simulated)
//         Arguments.of("localhost", 2147483647, IOException.class), Arguments.of("192.0.2.1", 514, IOException.class), Arguments.of("10.255.255.255", 514, SocketException.class));
//     }

    /**
     * Creates a fresh {@link SyslogOutputStream} using the host and port that
     * were supplied to the constructor.  The newly created stream is stored as
     * the current delegate and also returned to the caller.
     *
     * @return a new {@link SyslogOutputStream} instance.
     * @throws IOException if the underlying {@link SyslogOutputStream}
     *                     constructor throws an exception (e.g. unknown host,
     *                     socket error, etc.).
     */
    public OutputStream openNewOutputStream() throws IOException {
        // The SyslogOutputStream constructor may throw various checked
        // exceptions; we let them propagate unchanged.
        OutputStream newStream = new SyslogOutputStream(syslogHost, port);
        this.delegate = newStream;
        return newStream;
    }

    /**
     * Returns a human readable description of this output stream.
     *
     * @return a description containing the host and port.
     */
    public String getDescription() {
        return "Syslog host='" + Objects.toString(syslogHost, "null") + "', port=" + port;
    }

    private OutputStream delegate() throws IOException {
        if (delegate == null) {
            // Lazily create the underlying stream on first write.
            openNewOutputStream();
        }
        return delegate;
    }

    /**
     * Verifies that {@link ResilientSyslogOutputStream#openNewOutputStream()}
     * creates a {@link SyslogOutputStream} with the host and port supplied to the
     * {@code ResilientSyslogOutputStream} constructor and returns that instance.
     *
     * The test uses Mockito's inline mock maker to mock the construction of
     * {@code SyslogOutputStream} so that no real network connection is attempted.
     */
//     @Test
//     void openNewOutputStreamCreatesSyslogOutputStream() throws Exception {
//         // given
//         final String syslogHost = "example.com";
//         final int syslogPort = 514;
//         // capture constructor arguments of the mocked SyslogOutputStream
//         List<List<?>> capturedArgs = new ArrayList<>();
//         try (MockedConstruction<SyslogOutputStream> mocked = org.mockito.Mockito.mockConstruction(SyslogOutputStream.class, (mock, context) -> capturedArgs.add(context.arguments()))) {
//             // the class under test
//             ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(syslogHost, syslogPort);
//             // when
//             OutputStream os = resilient.openNewOutputStream();
//             // then
//             // exactly one SyslogOutputStream should have been constructed
//             assertEquals(1, mocked.constructed().size(), "SyslogOutputStream should be constructed exactly once");
//             // the returned OutputStream must be the mock that was created
//             SyslogOutputStream constructedMock = mocked.constructed().get(0);
//             assertSame(constructedMock, os, "The OutputStream returned by openNewOutputStream() must be the constructed SyslogOutputStream mock");
//             // verify constructor arguments
//             assertEquals(2, capturedArgs.get(0).size(), "Constructor should receive two arguments");
//             assertEquals(syslogHost, capturedArgs.get(0).get(0), "SyslogOutputStream should be constructed with the provided host");
//             assertEquals(syslogPort, capturedArgs.get(0).get(1), "SyslogOutputStream should be constructed with the provided port");
//         }
//     }

    /**
     * Parameterised test that verifies {@link ResilientSyslogOutputStream#openNewOutputStream()}
     * creates a {@link SyslogOutputStream} with the supplied host/port and correctly
     * propagates any constructor exception.
     *
     * @param syslogHost       the host name (may be {@code null} or empty)
     * @param port             the port number
     * @param expectedException the exception class that should be thrown, or {@code null}
     *                          for a successful construction
     */
//     @ParameterizedTest(name = "[{index}] host=''{0}'', port={1}, expects={2}")
//     @MethodSource("provideOpenNewOutputStreamCases")
//     void openNewOutputStream_behaviour(String syslogHost, int port, Class<? extends Exception> expectedException) throws Exception {
//         // Mock the construction of SyslogOutputStream.
//         // If an exception is expected, the initializer throws it, which mimics
//         // the real constructor throwing the same exception.
//         try (MockedConstruction<SyslogOutputStream> mocked = mockConstruction(SyslogOutputStream.class, (mock, context) -> {
//             if (expectedException != null) {
//                 Exception toThrow;
//                 if (expectedException == UnknownHostException.class) {
//                     toThrow = new UnknownHostException("mocked unknown host");
//                 } else if (expectedException == SocketException.class) {
//                     toThrow = new SocketException("mocked socket exception");
//                 } else if (expectedException == IOException.class) {
//                     toThrow = new IOException("mocked IO exception");
//                 } else {
//                     // Fallback – use reflection to instantiate the exception
//                     toThrow = expectedException.getDeclaredConstructor().newInstance();
//                 }
//                 throw toThrow;
//             }
//             // No exception → the mock instance will be returned.
//         })) {
//             // GIVEN – a ResilientSyslogOutputStream configured with the test data
//             ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(syslogHost, port);
//             // WHEN / THEN – invoke the method and verify the outcome
//             if (expectedException == null) {
//                 // Success path – a mock SyslogOutputStream should be returned.
//                 OutputStream os = resilient.openNewOutputStream();
//                 assertNotNull(os, "Returned OutputStream must not be null");
//                 assertEquals(1, mocked.constructed().size(), "Exactly one SyslogOutputStream should have been constructed");
//                 assertSame(mocked.constructed().get(0), os, "The returned OutputStream should be the mock created by Mockito");
//             } else {
//                 // Failure path – the expected exception must be thrown.
//                 Exception thrown = assertThrows(expectedException, resilient::openNewOutputStream, "Expected " + expectedException.getSimpleName() + " was not thrown");
//                 assertNotNull(thrown.getMessage(), "Exception should contain a message (useful for debugging)");
//             }
//         }
//     }

    @Override
    public void write(int b) throws IOException {
        delegate().write(b);
    }

    @Override
    public void write(byte[] b) throws IOException {
        delegate().write(b);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        delegate().write(b, off, len);
    }

    @Override
    public void flush() throws IOException {
        if (delegate != null) {
            delegate.flush();
        }
    }

    @Override
    public void close() throws IOException {
        if (delegate != null) {
            delegate.close();
        }
    }
}