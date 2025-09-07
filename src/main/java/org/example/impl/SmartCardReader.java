package org.example.impl;

import org.example.interfaces.CardReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.smartcardio.*;
import java.util.ArrayList;
import java.util.List;

public class SmartCardReader implements CardReader {
    
    private static final Logger logger = LoggerFactory.getLogger(SmartCardReader.class);
    
    private TerminalFactory terminalFactory;
    private CardTerminal terminal;
    private Card card;
    private CardChannel channel;
    private boolean connected = false;
    
    public SmartCardReader() {
        try {
            this.terminalFactory = TerminalFactory.getDefault();
        } catch (Exception e) {
            // TerminalFactory initialization failed
        }
    }
    
    @Override
    public List<String> getAvailableReaders() {
        List<String> readers = new ArrayList<>();
        try {
            if (terminalFactory != null) {
                CardTerminals terminals = terminalFactory.terminals();
                for (CardTerminal terminal : terminals.list()) {
                    readers.add(terminal.getName());
                }
            }
        } catch (Exception e) {
            // Failed to get readers
        }
        return readers;
    }
    
    @Override
    public boolean connect(String readerName) {
        try {
            if (terminalFactory == null) {
                return false;
            }
            
            CardTerminals terminals = terminalFactory.terminals();
            terminal = terminals.getTerminal(readerName);
            
            if (terminal == null || !terminal.isCardPresent()) {
                return false;
            }
            
            card = terminal.connect("*");
            channel = card.getBasicChannel();
            connected = true;
            return true;
        } catch (Exception e) {
            connected = false;
            return false;
        }
    }
    
    @Override
    public void disconnect() {
        try {
            if (card != null) {
                card.disconnect(false);
                card = null;
                channel = null;
            }
            connected = false;
        } catch (Exception e) {
            // Ignore disconnect errors
        }
    }
    
    @Override
    public boolean isConnected() {
        return connected && card != null && channel != null;
    }
    
    @Override
    public byte[] sendCommand(byte[] command) {
        if (!isConnected()) {
            return null;
        }
        
        try {
            CommandAPDU commandAPDU = new CommandAPDU(command);
            ResponseAPDU response = channel.transmit(commandAPDU);
            return response.getBytes();
        } catch (Exception e) {
            return null;
        }
    }
}
