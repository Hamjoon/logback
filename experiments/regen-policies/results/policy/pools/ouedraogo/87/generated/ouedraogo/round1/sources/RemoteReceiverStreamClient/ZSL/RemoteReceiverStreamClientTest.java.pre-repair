package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /**
     * Helper {@link Context} implementation that records added {@link Status}
     * objects so that we can assert on messages produced by {@link ContextAwareBase}.
     */
    private static class RecordingContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.add(new SimpleStatus(Status.INFO, msg, null, this)); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.INFO, msg, ex, this)); }
        @Override public void addWarn(String msg) { statusManager.add(new SimpleStatus(Status.WARN, msg, null, this)); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.WARN, msg, ex, this)); }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(Status.ERROR, msg, null, this)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.ERROR, msg, ex, this)); }
        // The remaining Context methods are not needed for these tests
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public List<Object> getCopyOfListenerList() { return null; }
        @Override public void pushObject(String key, Object value) {}
        @Override public void popObject(String key) {}
        @Override public void register(Object o) {}
        @Override public void deregister(Object o) {}
        @Override public long getBirthTime() { return 0; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Very small {@link StatusManager} implementation that just stores statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.List<Status> list = new java.util.ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(list); }
        // Other methods are not required for the tests
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg, null, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex, null)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg, null, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex, null)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg, null, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex, null)); }
        @Override public void add(Status status) { list.add(status); }
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void addInfo(String msg, Object o) {}
        @Override public void addInfo(String msg, Throwable ex, Object o) {}
        @Override public void addWarn(String msg, Object o) {}
        @Override public void addWarn(String msg, Throwable ex, Object o) {}
        @Override public void addError(String msg, Object o) {}
        @Override public void addError(String msg, Throwable ex, Object o) {}
        @Override public void add(Status status, Object o) {}
        @Override public void add(Status status, Object o, int i) {}
        @Override public void addInfo(String msg, Object o, int i) {}
        @Override public void addInfo(String msg, Throwable ex, Object o, int i) {}
        @Override public void addWarn(String msg, Object o, int i) {}
        @Override public void addWarn(String msg, Throwable ex, Object o, int i) {}
        @Override public void addError(String msg, Object o, int i) {}
        @Override public void addError(String msg, Throwable ex, Object o, int i) {}
        @Override public void addInfo(String msg, String s) {}
        @Override public void addInfo(String msg, String s, Throwable ex) {}
        @Override public void addWarn(String msg, String s) {}
        @Override public void addWarn(String msg, String s, Throwable ex) {}
        @Override public void addError(String msg, String s) {}
        @Override public void addError(String msg, String s, Throwable ex) {}
        @Override public void addInfo(String msg, String s, Object o) {}
        @Override public void addInfo(String msg, String s, Throwable ex, Object o) {}
        @Override public void addWarn(String msg, String s, Object o) {}
        @Override public void addWarn(String msg, String s, Throwable ex, Object o) {}
        @Override public void addError(String msg, String s, Object o) {}
        @Override public void addError(String msg, String s, Throwable ex, Object o) {}
    }

    /** Simple {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final Context context;

        SimpleStatus(int level, String message, Throwable throwable, Context context) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.context = context;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public Context getContext() { return context; }
    }

    /** An {@link OutputStream} that always throws {@link IOException} on write. */
    private static class ThrowingOutputStream extends OutputStream {
        @Override public void write(int b) throws IOException { throw new IOException("forced"); }
        @Override public void write(byte[] b) throws IOException { throw new IOException("forced"); }
        @Override public void write(byte[] b, int off, int len) throws IOException { throw new IOException("forced"); }
        @Override public void flush() throws IOException { throw new IOException("forced"); }
        @Override public void close() throws IOException { /* no‑op */ }
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("1", new ByteArrayOutputStream());
        client.offer("test"); // should throw because queue is not set
    }

    @Test
    public void testSetQueueAndOffer() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("2", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        assertTrue(client.offer("hello"));
        assertEquals("hello", q.poll());
    }

    @Test
    public void testCloseWithNullSocketDoesNothing() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("3", new ByteArrayOutputStream());
        // No exception should be thrown
        client.close();
    }

    @Test
    public void testCloseWithRealSocketClosesIt() throws Exception {
        // Create a server socket and connect a client socket to it
        ServerSocket serverSocket = new ServerSocket(0); // any free port
        int port = serverSocket.getLocalPort();
        Socket clientSide = new Socket("127.0.0.1", port);
        // Accept the connection on the server side (not used further)
        Socket serverSide = serverSocket.accept();

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("4", clientSide);
        client.close();

        assertTrue("Socket should be closed after close()", clientSide.isClosed());

        // clean up
        serverSide.close();
        serverSocket.close();
    }

    @Test
    public void testRunWritesObjectsAndClosesProperly() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("5", baos);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        client.setContext(new RecordingContext());

        Thread t = new Thread(client);
        t.start();

        // Offer a few events
        q.offer("first");
        q.offer("second");
        q.offer(42);

        // Give the thread a moment to process
        Thread.sleep(200);

        // Interrupt the thread to stop the loop
        t.interrupt();
        t.join(1000); // wait for termination

        // Verify that the objects were written to the stream in order
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        assertEquals("first", ois.readObject());
        assertEquals("second", ois.readObject());
        assertEquals(42, ois.readObject());
        ois.close();

        // Verify that a "connection closed" info message was recorded
        RecordingContext ctx = (RecordingContext) client.getContext();
        boolean foundCloseInfo = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("connection closed"));
        assertTrue("Expected connection closed info message", foundCloseInfo);
    }

    @Test
    public void testRunHandlesIOExceptionGracefully() throws Exception {
        ThrowingOutputStream throwingOut = new ThrowingOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("6", throwingOut);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        RecordingContext ctx = new RecordingContext();
        client.setContext(ctx);

        Thread t = new Thread(client);
        t.start();

        // Place a single event; the write will throw IOException
        q.offer("will fail");

        // Give the thread a moment to attempt the write and hit the exception
        Thread.sleep(200);

        // Interrupt to ensure termination (the thread may already have exited)
        t.interrupt();
        t.join(1000);

        // The status manager should contain an error message that includes the client id and the exception
        boolean containsError = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("client 6:"));
        assertTrue("Expected an error status due to IOException", containsError);
    }
}
