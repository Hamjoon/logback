package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TokenConverter_setNext_Test {

    private DummyTokenConverter first;

    private DummyTokenConverter second;

    // used only in chain‑link test
    private DummyTokenConverter third;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class DummyTokenConverter extends TokenConverter {

        DummyTokenConverter(int type) {
            super(type);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise distinct converters for each test.
        first = new DummyTokenConverter(TokenConverter.IDENTITY);
        second = new DummyTokenConverter(TokenConverter.INTEGER);
        third = new DummyTokenConverter(TokenConverter.DATE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        first = null;
        second = null;
        third = null;
    }

    @Test
    void setNext_assignsNextConverter() {
        // given
        assertNull(first.getNext(), "Initially, next should be null");
        // when
        first.setNext(second);
        // then
        assertSame(second, first.getNext(), "setNext should store the provided TokenConverter instance");
    }

    @Test
    void setNext_withNull_clearsNextReference() {
        // given
        first.setNext(second);
        assertNotNull(first.getNext(), "Precondition: next should be set");
        // when
        first.setNext(null);
        // then
        assertNull(first.getNext(), "Passing null to setNext should clear the next reference");
    }

    @Test
    void setNext_doesNotAlterType() {
        // given
        int originalType = first.getType();
        // when
        first.setNext(second);
        // then
        assertEquals(originalType, first.getType(), "setNext must not modify the type TokenConverter_setNext_Testthe current TokenConverter");
    }

    @Test
    void setNext_selfReference_returnsSelf() {
        // description: Set the next token converter to the current object itself
        // and verify that getNext() returns a self‑reference without recursion issues.
        // when
        first.setNext(first);
        // then
        assertSame(first, first.getNext(), "When setNext is called with the same instance, getNext should return that instance");
    }

    @Test
    void setNext_newInstance_returnsSameInstance() {
        // description: Set the next token converter to a newly created instance
        // and ensure getNext() returns that exact instance.
        DummyTokenConverter fresh = new DummyTokenConverter(TokenConverter.INTEGER);
        // when
        first.setNext(fresh);
        // then
        assertSame(fresh, first.getNext(), "getNext should return the newly created TokenConverter that was passed to setNext");
    }

    @Test
    void setNext_chainOfThree_verifiesLinking() {
        // description: Create a small chain of three TokenConverter objects (head -> middle -> tail).
        // Verify that each getNext() call returns the correct linked node.
        // head = first, middle = second, tail = third
        first.setNext(second);
        second.setNext(third);
        // then
        assertSame(second, first.getNext(), "Head's next should be the middle converter");
        assertSame(third, second.getNext(), "Middle's next should be the tail converter");
        assertNull(third.getNext(), "Tail's next should be null (end of chain)");
    }
}
