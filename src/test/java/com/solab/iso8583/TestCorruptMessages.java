package com.solab.iso8583;

import com.solab.iso8583.parse.ConfigParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Messages come from the network, so corrupt ones must only cause a ParseException.
 */
class TestCorruptMessages {

    private static final String CONFIG = "<j8583-config><parse type='0200'>"
            + "<field num='2' type='LLVAR'/>"
            + "<field num='3' type='NUMERIC' length='6'/>"
            + "<field num='4' type='AMOUNT'/>"
            + "<field num='7' type='DATE10'/>"
            + "<field num='11' type='NUMERIC' length='5'/>"
            + "<field num='12' type='TIME'/>"
            + "<field num='13' type='DATE4'/>"
            + "<field num='14' type='DATE_EXP'/>"
            + "<field num='41' type='ALPHA' length='8'/>"
            + "<field num='48' type='LLLVAR'/>"
            + "<field num='52' type='BINARY' length='8'/>"
            + "<field num='55' type='LLLBIN'/>"
            + "<field num='60' type='LLLVAR'>"
            + "<field num='1' type='NUMERIC' length='3'/><field num='2' type='LLVAR'/></field>"
            + "</parse></j8583-config>";

    private MessageFactory<IsoMessage> mf;

    @BeforeEach
    void setUp() throws Exception {
        mf = ConfigParser.createFromReader(new StringReader(CONFIG));
        mf.setCharacterEncoding("UTF-8");
    }

    private byte[] validMessage() {
        Date now = new Date();
        return mf.newMessage(0x200)
                .setValue(2, "4111111111111111", IsoType.LLVAR, 0)
                .setValue(3, 0, IsoType.NUMERIC, 6)
                .setValue(4, new BigDecimal("12.34"), IsoType.AMOUNT, 0)
                .setValue(7, now, IsoType.DATE10, 0)
                .setValue(11, 12345, IsoType.NUMERIC, 5)
                .setValue(12, now, IsoType.TIME, 0)
                .setValue(13, now, IsoType.DATE4, 0)
                .setValue(14, now, IsoType.DATE_EXP, 0)
                .setValue(41, "TERM0001", IsoType.ALPHA, 8)
                .setValue(48, "additional data", IsoType.LLLVAR, 0)
                .setValue(52, new byte[8], IsoType.BINARY, 8)
                .setValue(55, new byte[]{1, 2, 3}, IsoType.LLLBIN, 0)
                .setValue(60, "12303abc", IsoType.LLLVAR, 0)
                .writeData();
    }

    @ParameterizedTest
    @CsvSource({"false,false", "false,true", "true,false", "true,true"})
    void onlyThrowsParseException(boolean binary, boolean forceStringEncoding) throws Exception {
        mf.setUseBinaryMessages(binary);
        mf.setForceStringEncoding(forceStringEncoding);
        byte[] valid = validMessage();
        mf.parseMessage(valid, 0);
        Random random = new Random(8583); // fixed seed, so failures can be reproduced
        for (int i = 0; i < 500; i++) {
            byte[] corrupt = i % 4 == 0 ? Arrays.copyOf(valid, random.nextInt(valid.length)) : valid.clone();
            for (int j = 0; j < i % 4; j++) {
                corrupt[random.nextInt(corrupt.length)] = (byte) random.nextInt(256);
            }
            try {
                mf.parseMessage(corrupt, 0);
            } catch (ParseException expected) {
                // the only exception callers should have to handle
            } catch (RuntimeException e) {
                throw new AssertionError("Mutation " + i, e);
            }
        }
    }

    @Test
    void truncatedOddLengthBinaryNumeric() {
        mf.setUseBinaryMessages(true);
        byte[] message = mf.newMessage(0x200).setValue(11, 12345, IsoType.NUMERIC, 5).writeData();
        ParseException e = assertThrows(ParseException.class,
                () -> mf.parseMessage(Arrays.copyOf(message, message.length - 1), 0));
        assertEquals("Cannot parse NUMERIC field 11, pos 10: ArrayIndexOutOfBoundsException", e.getMessage());
        assertEquals(10, e.getErrorOffset());
    }

    @Test
    void compositeWithSubFieldLongerThanItsLength() throws Exception {
        // The sub-field is read, but fails when its length is used to find the next field
        MessageFactory<IsoMessage> factory = ConfigParser.createFromReader(new StringReader(
                "<j8583-config><parse type='0200'><field num='2' type='LLBCDBIN'>"
                + "<field num='1' type='NUMERIC' length='3'/></field></parse></j8583-config>"));
        byte[] message = "02004000000000000000020000".getBytes(StandardCharsets.US_ASCII);
        ParseException e = assertThrows(ParseException.class, () -> factory.parseMessage(message, 0));
        assertEquals("Cannot parse LLBCDBIN field 2, pos 20: IllegalArgumentException", e.getMessage());
    }

    @Test
    void errorsDoNotContainFieldValues() {
        mf.setCustomField(48, new CustomField<Long>() {
            @Override
            public Long decodeField(String value) {
                return Long.valueOf(value);
            }

            @Override
            public String encodeField(Long value) {
                return value.toString();
            }
        });
        assertValueNotShown(mf.newMessage(0x200).setValue(48, "4111-SECRET", IsoType.LLLVAR, 0).writeData());

        byte[] amount = mf.newMessage(0x200).setValue(4, BigDecimal.ONE, IsoType.AMOUNT, 0).writeData();
        byte[] secret = "4111-SECRET.".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(secret, 0, amount, amount.length - secret.length, secret.length);
        assertValueNotShown(amount);
    }

    private void assertValueNotShown(byte[] message) {
        ParseException e = assertThrows(ParseException.class, () -> mf.parseMessage(message, 0));
        StringWriter trace = new StringWriter();
        e.printStackTrace(new PrintWriter(trace, true));
        assertFalse(trace.toString().contains("4111"), trace::toString);
    }
}
