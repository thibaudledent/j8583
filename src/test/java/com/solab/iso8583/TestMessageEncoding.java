package com.solab.iso8583;

import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.nio.charset.Charset;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invalid encodings must be rejected instead of producing incomplete messages, and
 * responses must be encoded the same way as the request.
 */
class TestMessageEncoding {

    @Test
    void factoryRejectsInvalidEncodings() {
        MessageFactory<IsoMessage> mf = new MessageFactory<>();
        mf.setCharacterEncoding("UTF-8");
        assertThrows(IllegalArgumentException.class, () -> mf.setCharacterEncoding(null));
        assertThrows(IllegalArgumentException.class, () -> mf.setCharacterEncoding("UTF-88"));
        assertThrows(IllegalArgumentException.class, () -> mf.setCharacterEncoding("not a charset"));
        assertEquals("UTF-8", mf.getCharacterEncoding());
    }

    @Test
    void messageRejectsInvalidEncodings() {
        IsoMessage m = new IsoMessage();
        m.setCharacterEncoding("UTF-8");
        assertThrows(IllegalArgumentException.class, () -> m.setCharacterEncoding(null));
        assertThrows(IllegalArgumentException.class, () -> m.setCharacterEncoding("UTF-88"));
        assertEquals("UTF-8", m.getCharacterEncoding());
    }

    @Test
    void writeDataFailsInsteadOfDroppingAField() {
        IsoMessage m = new IsoMessage();
        m.setType(0x200);
        m.setValue(41, "TERM0001", IsoType.ALPHA, 8);
        m.getField(41).setCharacterEncoding("UTF-88");
        UncheckedIOException e = assertThrows(UncheckedIOException.class, m::writeData);
        assertTrue(e.getMessage().contains("41"), e.getMessage());
    }

    @Test
    void responseKeepsForcedStringEncoding() throws Exception {
        MessageFactory<IsoMessage> mf = new MessageFactory<>();
        mf.setCharacterEncoding("Cp1047");
        mf.setForceStringEncoding(true);
        IsoMessage request = mf.newMessage(0x200);
        request.setValue(3, "123456", IsoType.NUMERIC, 6);
        request.setValue(48, "abc", IsoType.LLLVAR, 0);

        byte[] response = mf.createResponse(request).writeData();

        assertEquals("02102000000000010000123456003abc", new String(response, Charset.forName("Cp1047")));
    }

    @Test
    void responseUsesBinaryIsoHeader() {
        MessageFactory<IsoMessage> mf = new MessageFactory<>();
        byte[] header = {1, 2, 3};
        mf.setBinaryIsoHeader(0x210, header);

        IsoMessage response = mf.createResponse(mf.newMessage(0x200));

        assertArrayEquals(header, response.getBinaryIsoHeader());
    }
}
