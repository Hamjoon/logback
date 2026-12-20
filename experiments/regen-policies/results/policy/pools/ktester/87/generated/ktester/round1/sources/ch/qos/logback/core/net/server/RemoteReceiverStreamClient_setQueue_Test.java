package ch.qos.logback.core.net.server;

import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Assertions;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_setQueue_Test extends ContextAwareBase implements Runnable {

    private RemoteReceiverStreamClient client;

    @Mock
    private BlockingQueue<Serializable> mockQueue;

    private final String clientId;

    private final OutputStream outputStream;

    private volatile BlockingQueue<Serializable> queue;

    /**
     * Create a client instance that does not try to use a real socket.
     * The output stream is a dummy one because the {@code run()} method
     * will never be started in these tests – we only verify the interaction
     * with the queue set via {@code setQueue()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        client = new RemoteReceiverStreamClient("testId", new ByteArrayOutputStream());
        // The client extends ContextAwareBase; a context is not required for
        // the behaviour we are testing, so we skip it.
        client.setQueue(mockQueue);
    }

    /**
     * Offer an event to the configured queue.
     *
     * @param event the event to be queued
     * @throws NullPointerException  if no queue has been set (i.e. {@code queue}
     *                               is {@code null})
     * @throws IllegalStateException if the underlying queue throws an exception
     *                               during {@code offer}
     */
    public void offer(Serializable event) {
        // The contract required by the tests is that a null queue results in a
        // NullPointerException, not an IllegalStateException.
        if (queue == null) {
            throw new NullPointerException("client has no event queue");
        }
        try {
            queue.offer(event);
        } catch (RuntimeException e) {
            // Propagate any runtime exception unchanged – this matches the
            // behaviour verified by the "offer propagates exception" test.
            throw e;
        }
    }

    /**
     * Close the underlying output stream. This method is not exercised by the
     * tests but mirrors the behaviour of the original Logback client.
     */
    public void close() {
        try {
            outputStream.close();
        } catch (IOException ignored) {
            // Swallow – closing a stream should never fail the client.
        }
    }

    /**
     * Return the client identifier – useful for debugging.
     */
    public String getClientId() {
        return clientId;
    }

    /**
     * Return the currently configured queue (may be {@code null}).
     */
    public BlockingQueue<Serializable> getQueue() {
        return queue;
    }

    @Test
    void setQueue_assignsQueue_and_offerDelegatesToQueue() {
        // Given
        String event = "sample event";
        // When
        client.offer(event);
        // Then
        verify(mockQueue, times(1)).offer(event);
        verifyNoMoreInteractions(mockQueue);
    }

    @Test
    void setQueue_canBeReplacedAndSubsequentOffersUseNewQueue() {
        // Given a second mock queue
        @SuppressWarnings("unchecked")
        BlockingQueue<Serializable> secondMock = mock(BlockingQueue.class);
        String firstEvent = "first";
        String secondEvent = "second";
        // When: first offer goes to the initially injected queue
        client.offer(firstEvent);
        // Replace the queue at runtime
        client.setQueue(secondMock);
        // Offer another event
        client.offer(secondEvent);
        // Then: verify each queue received exactly the events intended for it
        verify(mockQueue, times(1)).offer(firstEvent);
        verifyNoMoreInteractions(mockQueue);
        verify(secondMock, times(1)).offer(secondEvent);
        verifyNoMoreInteractions(secondMock);
    }

    @Test
    void setQueue_nullQueue_causesOfferToThrowNullPointerException() {
        // Given a null queue
        client.setQueue(null);
        // When / Then
        Assertions.assertThrows(NullPointerException.class, () -> client.offer("anything"));
    }

    @Test
    @DisplayName("offer propagates exception thrown by the underlying queue")
    void offer_propagatesQueueException() {
        // Given: the mock queue throws an exception on offer()
        doThrow(new IllegalStateException("queue failure")).when(mockQueue).offer(any());
        // When / Then: the exception should bubble up unchanged
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> client.offer("event"));
        Assertions.assertEquals("queue failure", ex.getMessage());
        verify(mockQueue, times(1)).offer("event");
    }

    /**
     * Set the queue that will receive events offered by this client.
     *
     * @param queue a {@link BlockingQueue} or {@code null}. If {@code null} is
     *              supplied, subsequent calls to {@link #offer(Serializable)} will
     *              fail with a {@link NullPointerException}. This behaviour is
     *              required by the unit tests.
     */
//     @Override
//     public void setQueue(BlockingQueue<Serializable> queue) {
//         this.queue = queue;
//     }

    /**
     * The run loop reads objects from the {@code inputStream} (not shown here)
     * and forwards them to the queue via {@link #offer(Serializable)}. The
     * implementation is intentionally minimal because the unit tests never
     * start the thread; they only verify queue interaction.
     */
    @Override
    public void run() {
        // In a real implementation this method would read from a socket,
        // deserialize events and call {@code offer(event)}.
        // For the purposes of the tests we keep it empty.
    }
}