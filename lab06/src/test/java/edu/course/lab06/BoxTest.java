package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void storesString() {
        Box<String> box = new Box<>();
        box.set("hello");
        assertEquals("hello", box.get());
    }

    @Test
    void storesInteger() {
        Box<Integer> box = new Box<>(42);
        assertEquals(42, box.get());
    }

    // Не компилируется: new Box<String>().set(42);
    // Параметр типа T не даёт положить Integer в Box<String>.
}