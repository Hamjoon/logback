package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /**
     * Concrete implementation of the abstract class that supplies the
     * minimal behaviour required for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // expose the runner created during start()
        TestServerRunner testRunner;

        // simple transformer that returns the string itself (String implements Serializable)
        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                return event;
            }
        };

        @Override
        protected void postProcessEvent(String event) {
            // no post‑processing needed for the tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /**
         * Override the socket factory so that no real network resources are used.
         */
        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return new ServerSocketFactory() {
                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                    // bind to an arbitrary free port – we never accept connections
                    return new ServerSocket(0);
                }
            };
        }

        /**
         * Provide a dummy listener – the listener is never used by the tests.
         */
        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() {
                    return null;
                }

                @Override
                public void close() {
                    // nothing to close
                }
            };
        }

        /**
         * Return a test‑specific runner that records the client and the
         * events offered to it.
         */
        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                       Executor executor) {
            testRunner = new TestServerRunner();
            // run the runner immediately so that the isRunning flag is set
            executor.execute(testRunner);
            return testRunner;
        }

        TestServerRunner getTestRunner() {
            return testRunner;
        }

        /**
         * Minimal ServerRunner implementation used only by the unit tests.
         */
        class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

            volatile boolean stopped = false;
            volatile boolean running = false;
            final TestClient client = new TestClient();

            @Override
            public void run() {
                running = true;
                // the runner does nothing else – the test drives the accept() call
            }

            @Override
            public boolean isRunning() {
                return running;
            }

            @Override
            public void stop() throws IOException {
                stopped = true;
            }

            @Override
            public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
                visitor.visit(client);
            }

            // ContextAware methods – not needed for the tests
            @Override
            public void setContext(ch.qos.logback.core.Context context) {
                // no‑op
            }

            @Override
            public ch.qos.logback.core.Context getContext() {
                return null;
            }
        }

        /**
         * Minimal RemoteReceiverClient implementation that records the last
         * offered Serializable.
         */
        class TestClient implements RemoteReceiverClient {

            volatile Serializable offeredEvent = null;

            @Override
            public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
                // not required for the tests
            }

            @Override
            public boolean offer(Serializable event) {
                offeredEvent = event;
                return true;
            }

            // ContextAware methods – not needed for the tests
            @Override
            public void addStatus(ch.qos.logback.core.status.Status status) { }

            @Override
            public void addInfo(String msg) { }

            @Override
            public void addInfo(String msg, Throwable ex) { }

            @Override
            public void addWarn(String msg) { }

            @Override
            public void addWarn(String msg, Throwable ex) { }

            @Override
            public void addError(String msg) { }

            @Override
            public void addError(String msg, Throwable ex) { }

            @Override
            public ch.qos.logback.core.Context getContext() {
                return null;
            }

            @Override
            public void setContext(ch.qos.logback.core.Context context) {
                // no‑op
            }
        }
    }

    /**
     * Verify that the simple bean properties work as expected.
     */
    @Test
    public void testGettersAndSetters() {
        TestAppender appender = new TestAppender();

        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setBacklog(200);
        assertEquals(200, appender.getBacklog());

        appender.setClientQueueSize(500);
        assertEquals(500, appender.getClientQueueSize());

        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    /**
     * The {@code getInetAddress()} method should return {@code null} when no
     * address is configured and a proper {@link InetAddress} otherwise.
     */
    @Test
    public void testGetInetAddress() throws UnknownHostException {
        TestAppender appender = new TestAppender();

        // when address is null
        assertNull(appender.getInetAddress());

        // when a valid address is supplied
        appender.setAddress("127.0.0.1");
        InetAddress inet = appender.getInetAddress();
        assertNotNull(inet);
        assertEquals("127.0.0.1", inet.getHostAddress());
    }

    /**
     * Starting the appender should create a runner, execute it and set the
     * appender to the started state.
     */
    @Test
    public void testStart() {
        TestAppender appender = new TestAppender();

        // use a context with a synchronous executor so that the runner runs
        // in the calling thread
        ContextBase ctx = new ContextBase() {
            @Override
            public java.util.concurrent.ExecutorService getExecutorService() {
                // a single‑thread executor that runs tasks immediately
                return java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r);
                    t.setDaemon(true);
                    t.start();
                    return t;
                });
            }
        };
        appender.setContext(ctx);

        assertFalse(appender.isStarted());
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // the runner should have been created and executed
        TestAppender.TestServerRunner runner = appender.getTestRunner();
        assertNotNull(runner);
        // give the async thread a moment to set the flag
        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) { }
        assertTrue("Runner should be marked as running", runner.isRunning());
    }

    /**
     * Stopping the appender must invoke {@code ServerRunner.stop()} and
     * transition the appender to the stopped state.
     */
    @Test
    public void testStop() {
        TestAppender appender = new TestAppender();

        // same synchronous context as in testStart()
        ContextBase ctx = new ContextBase() {
            @Override
            public java.util.concurrent.ExecutorService getExecutorService() {
                return Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r);
                    t.setDaemon(true);
                    t.start();
                    return t;
                });
            }
        };
        appender.setContext(ctx);
        appender.start();

        TestAppender.TestServerRunner runner = appender.getTestRunner();
        assertNotNull(runner);
        assertFalse(runner.stopped);

        appender.stop();

        assertFalse("Appender should be stopped", appender.isStarted());
        assertTrue("Runner.stop() should have been called", runner.stopped);
    }

    /**
     * The {@code append()} method must transform the event, then offer it to
     * the client via the runner.
     */
    @Test
    public void testAppend() {
        TestAppender appender = new TestAppender();

        // use a synchronous context to avoid background threads
        ContextBase ctx = new ContextBase() {
            @Override
            public java.util.concurrent.ExecutorService getExecutorService() {
                return Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r);
                    t.setDaemon(true);
                    t.start();
                    return t;
                });
            }
        };
        appender.setContext(ctx);
        appender.start();

        String testMessage = "hello‑world";
        appender.doAppend(testMessage);

        TestAppender.TestServerRunner runner = appender.getTestRunner();
        assertNotNull(runner);
        assertEquals("The client should have received the serialized event",
                testMessage, runner.client.offeredEvent);
    }

    /**
     * Verify that calling {@code start()} when the appender is already
     * started does not create a second runner.
     */
    @Test
    public void testStartWhenAlreadyStarted() {
        TestAppender appender = new TestAppender();

        ContextBase ctx = new ContextBase() {
            @Override
            public java.util.concurrent.ExecutorService getExecutorService() {
                return Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r);
                    t.setDaemon(true);
                    t.start();
                    return t;
                });
            }
        };
        appender.setContext(ctx);
        appender.start();

        TestAppender.TestServerRunner firstRunner = appender.getTestRunner();
        assertNotNull(firstRunner);

        // invoke start again – should be a no‑op
        appender.start();

        // the runner reference must still be the same instance
        assertSame("A second runner must not be created", firstRunner, appender.getTestRunner());
    }
}
