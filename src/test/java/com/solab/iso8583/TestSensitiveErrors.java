package com.solab.iso8583;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Exceptions usually end up in logs, so their messages must not contain field values.
 */
class TestSensitiveErrors {

    private static final String PAN = "4111111111111111";

    @Test
    void numericStringTooLong() {
        IsoMessage m = new IsoMessage();
        m.setValue(2, PAN, IsoType.NUMERIC, 6);
        assertMessage("Numeric value has 16 characters, more than the field length 6", m::writeData);
    }

    @Test
    void numericLongTooLong() {
        IsoMessage m = new IsoMessage();
        m.setValue(2, Long.valueOf(PAN), IsoType.NUMERIC, 6);
        assertMessage("Numeric value has 16 characters, more than the field length 6", m::writeData);
    }

    @Test
    void missingLength() {
        assertMessage("Length must be greater than zero for type NUMERIC",
                () -> new IsoValue<>(IsoType.NUMERIC, PAN, 0));
    }

    private static void assertMessage(String expected, Executable code) {
        assertEquals(expected, assertThrows(IllegalArgumentException.class, code).getMessage());
    }
}
