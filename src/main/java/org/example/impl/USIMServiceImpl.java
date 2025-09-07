package org.example.impl;

import org.example.interfaces.CardReader;
import org.example.interfaces.EFsumeParser;
import org.example.interfaces.USIMCard;
import org.example.interfaces.USIMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class USIMServiceImpl implements USIMService {
    
    private static final Logger logger = LoggerFactory.getLogger(USIMServiceImpl.class);
    
    private CardReader cardReader;
    private USIMCard usimCard;
    private EFsumeParser efsumeParser;
    private boolean initialized = false;
    
    @Override
    public boolean initialize() {
        try {
            this.cardReader = new SmartCardReader();
            this.usimCard = new USIMCardImpl(cardReader);
            this.efsumeParser = new EFsumeParserImpl();
            initialized = true;
            return true;
        } catch (Exception e) {
            initialized = false;
            return false;
        }
    }
    
    @Override
    public String readEFsume() {
        if (!initialized || !cardReader.isConnected()) {
            return "Service not initialized or not connected";
        }
        
        try {
            byte[] efsumeData = usimCard.readEFsume();
            if (efsumeData == null) {
                return "Failed to read EFsume file";
            }
            return efsumeParser.parse(efsumeData);
        } catch (Exception e) {
            return "Error reading EFsume: " + e.getMessage();
        }
    }
    
    @Override
    public List<String> getAvailableReaders() {
        if (!initialized) {
            return List.of();
        }
        try {
            return cardReader.getAvailableReaders();
        } catch (Exception e) {
            return List.of();
        }
    }
    
    @Override
    public boolean connectToReader(String readerName) {
        if (!initialized) {
            return false;
        }
        try {
            return cardReader.connect(readerName);
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public void disconnect() {
        if (cardReader != null) {
            try {
                cardReader.disconnect();
            } catch (Exception e) {
                // Ignore disconnect errors
            }
        }
    }
    
    @Override
    public boolean isConnected() {
        return initialized && cardReader != null && cardReader.isConnected();
    }
}
