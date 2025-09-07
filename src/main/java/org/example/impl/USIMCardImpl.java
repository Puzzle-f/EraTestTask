package org.example.impl;

import org.example.interfaces.CardReader;
import org.example.interfaces.USIMCard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class USIMCardImpl implements USIMCard {
    
    private static final Logger logger = LoggerFactory.getLogger(USIMCardImpl.class);
    
    // AID для DFtelecom
    private static final byte[] DF_TELECOM_AID = {
        (byte) 0xA0, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x87, (byte) 0x10, (byte) 0x02
    };
    
    // FID для EFsume
    private static final byte[] EF_SUME_FID = {
        (byte) 0x6F, (byte) 0x07
    };
    
    private final CardReader cardReader;
    private byte[] atr;
    
    public USIMCardImpl(CardReader cardReader) {
        this.cardReader = cardReader;
    }
    
    @Override
    public boolean selectDFTelecom() {
        if (!cardReader.isConnected()) {
            logger.error("The card reader is not connected");
            return false;
        }
        
        try {
            // SELECT команда для выбора DFtelecom
            byte[] selectCommand = createSelectCommand(DF_TELECOM_AID);
            byte[] response = cardReader.sendCommand(selectCommand);
            
            if (response != null && response.length >= 2) {
                int sw1 = response[response.length - 2] & 0xFF;
                int sw2 = response[response.length - 1] & 0xFF;
                
                if (sw1 == 0x90 && sw2 == 0x00) {
                    logger.info("DFtelecom successfully selected");
                    return true;
                } else {
                    logger.error("DFtelecom selection error. SW: {:02X} {:02X}", sw1, sw2);
                }
            }
        } catch (Exception e) {
            logger.error("Error when choosing DFtelecom", e);
        }
        
        return false;
    }
    
    @Override
    public byte[] readEFsume() {
        if (!selectDFTelecom()) {
            logger.error("Couldn't select DFtelecom");
            return null;
        }
        
        try {
            // SELECT команда для выбора EFsume
            byte[] selectEFCommand = createSelectCommand(EF_SUME_FID);
            byte[] selectResponse = cardReader.sendCommand(selectEFCommand);
            
            if (selectResponse == null || selectResponse.length < 2) {
                logger.error("Selection error EFsume");
                return null;
            }
            
            int sw1 = selectResponse[selectResponse.length - 2] & 0xFF;
            int sw2 = selectResponse[selectResponse.length - 1] & 0xFF;
            
            if (sw1 != 0x90 || sw2 != 0x00) {
                logger.error("Selection error EFsume. SW: {:02X} {:02X}", sw1, sw2);
                return null;
            }
            
            // READ BINARY команда для чтения содержимого файла
            byte[] readCommand = createReadBinaryCommand();
            byte[] readResponse = cardReader.sendCommand(readCommand);
            
            if (readResponse != null && readResponse.length >= 2) {
                sw1 = readResponse[readResponse.length - 2] & 0xFF;
                sw2 = readResponse[readResponse.length - 1] & 0xFF;
                
                if (sw1 == 0x90 && sw2 == 0x00) {
                    byte[] data = new byte[readResponse.length - 2];
                    System.arraycopy(readResponse, 0, data, 0, data.length);
                    logger.info("EFsume успешно прочитан. Размер: {} байт", data.length);
                    return data;
                } else {
                    logger.error("Reading error EFsume. SW: {:02X} {:02X}", sw1, sw2);
                }
            }
        } catch (Exception e) {
            logger.error("Reading error EFsume", e);
        }
        
        return null;
    }
    
    @Override
    public boolean isCardPresent() {
        return cardReader.isConnected();
    }
    
    @Override
    public byte[] getATR() {
        return atr;
    }
    
    /**
     * Создать SELECT APDU команду
     */
    private byte[] createSelectCommand(byte[] aid) {
        byte[] command = new byte[6 + aid.length];
        command[0] = (byte) 0x00; // CLA
        command[1] = (byte) 0xA4; // INS (SELECT)
        command[2] = (byte) 0x04; // P1
        command[3] = (byte) 0x00; // P2
        command[4] = (byte) aid.length; // Lc
        System.arraycopy(aid, 0, command, 5, aid.length);
        command[command.length - 1] = (byte) 0x00; // Le
        
        return command;
    }
    
    /**
     * Создать READ BINARY APDU команду
     */
    private byte[] createReadBinaryCommand() {
        return new byte[]{
            (byte) 0x00, // CLA
            (byte) 0xB0, // INS (READ BINARY)
            (byte) 0x00, // P1 (offset high)
            (byte) 0x00, // P2 (offset low)
            (byte) 0x00  // Le (читать до конца)
        };
    }
}
