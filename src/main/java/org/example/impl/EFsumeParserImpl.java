package org.example.impl;

import org.example.interfaces.EFsumeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class EFsumeParserImpl implements EFsumeParser {

    private static final Logger logger = LoggerFactory.getLogger(EFsumeParserImpl.class);

    private static final int MIN_EFSUME_SIZE = 10;

    @Override
    public String parse(byte[] efsumeData) {
        if (!isValid(efsumeData)) {
            return "Error: Invalid EFsume data";
        }

        StringBuilder result = new StringBuilder();
        result.append("=== EFsume File Content ===\n\n");

        try {
            String textRepresentation = new String(efsumeData, StandardCharsets.UTF_8);
            result.append(escapeNonPrintable(textRepresentation));
            result.append("\n\n");
        } catch (Exception e) {
            result.append("Error parsing data: ").append(e.getMessage());
        }

        return result.toString();
    }

    @Override
    public boolean isValid(byte[] efsumeData) {
        if (efsumeData == null || efsumeData.length < MIN_EFSUME_SIZE) {
            return false;
        }

        boolean allZeros = true;
        for (byte b : efsumeData) {
            if (b != 0) {
                allZeros = false;
                break;
            }
        }

        return !allZeros;
    }

    private String escapeNonPrintable(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 32 && c < 127) {
                result.append(c);
            } else {
                result.append(String.format("\\x%02X", (int) c));
            }
        }
        return result.toString();
    }
}
