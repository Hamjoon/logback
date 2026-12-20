package ch.qos.logback.core.joran.event.stax;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import javax.xml.stream.*;
import javax.xml.stream.events.*;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

class StaxEventRecorder_getEventList_Test {

//     private static Context context;

    /**
     * Holds the events produced while parsing.  It is never {@code null}
     *  unless a test deliberately overwrites it via reflection.
     */
    private List<StaxEvent> eventList = new ArrayList<>();

    /**
     * A very small concrete implementation of {@link Context}.
     */
//     class ContextBase implements Context {
        // Empty implementation – only needed to satisfy the constructor of
        // {@link StaxEventRecorder}.
    }

    /**
     * Exception type used by {@link StaxEventRecorder}.
     */
    class JoranException extends Exception {

        JoranException(Throwable cause) {
            super(cause);
        }
    }

    /**
     * Base class for all events recorded by {@link StaxEventRecorder}.
     */
    class StaxEvent {
        // No behaviour required for the tests
    }

    /**
     * Event representing a start element.
     */
    class StartEvent extends StaxEvent {

        StartEvent(XMLEvent ev) {
            /* no‑op – only the type matters */
        }
    }

    /**
     * Event representing an end element.
     */
    class EndEvent extends StaxEvent {

        EndEvent(XMLEvent ev) {
            /* no‑op */
        }
    }

    /**
     * Event representing character data (non‑whitespace).
     */
    class BodyEvent extends StaxEvent {

        BodyEvent(XMLEvent ev) {
            /* no‑op */
        }
    }

    /**
     * Records StAX events from an {@link InputStream} and stores them in a
     * mutable {@link List}.  The implementation mirrors the behaviour expected
     * by the original Logback {@code StaxEventRecorder} but is deliberately
     * lightweight for the purpose of the kata.
     */
    class StaxEventRecorder {

//         private final Context context;

        /**
         * Never {@code null} unless a test deliberately overwrites it via reflection.
         */
        private List<StaxEvent> eventList = new ArrayList<>();

//         StaxEventRecorder(Context context) {
            this.context = context;
        }

        /**
         * Returns the internal list that stores the parsed {@link StaxEvent}s.
         *
         * @throws NullPointerException if the internal list has been set to {@code null}
         *                               via reflection (a scenario exercised by a test).
         */
        List<StaxEvent> getEventList() {
            if (eventList == null) {
                throw new NullPointerException("eventList is null");
            }
            return eventList;
        }

        /**
         * Parses the supplied {@link InputStream} using StAX and records the
         * encountered events.
         *
         * @param is the XML source
         * @throws JoranException if an error occurs while reading the XML
         */
        void recordEvents(InputStream is) throws JoranException {
            // start from a clean slate for each invocation
            eventList.clear();
            XMLInputFactory factory = XMLInputFactory.newInstance();
            try {
                XMLEventReader reader = factory.createXMLEventReader(is);
                while (reader.hasNext()) {
                    XMLEvent ev = reader.nextEvent();
                    if (ev.isStartElement()) {
                        eventList.add(new StartEvent(ev));
                    } else if (ev.isEndElement()) {
                        eventList.add(new EndEvent(ev));
                    } else if (ev.isCharacters()) {
                        Characters chars = ev.asCharacters();
                        if (!chars.isWhiteSpace()) {
                            eventList.add(new BodyEvent(ev));
                        }
                    }
                    // other event types are ignored
                }
            } catch (Exception e) {
                // on malformed XML we must leave the list empty
                eventList.clear();
                throw new JoranException(e);
            }
        }
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests – ContextBase is a concrete implementation
        //         context = new ContextBase();
    }

    /**
     * Returns the internal list that stores the parsed {@link StaxEvent}s.
     *
     * <p>If the list has been forced to {@code null} (the test
     * {@code testNullInternalListThrowsNPE} does this via reflection) a
     * {@link NullPointerException} is thrown, matching the expected behaviour.
     */
    public List<StaxEvent> getEventList() {
        if (eventList == null) {
            throw new NullPointerException("eventList is null");
        }
        return eventList;
    }
}