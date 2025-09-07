package org.example.interfaces;

import java.util.List;

public interface CardReader {
    
    /**
     * Получить список доступных кард ридеров
     * @return список имен кард ридеров
     */
    List<String> getAvailableReaders();
    
    /**
     * Подключиться к указанному кард ридеру
     * @param readerName имя кард ридера
     * @return true если подключение успешно
     */
    boolean connect(String readerName);
    
    /**
     * Отключиться от кард ридера
     */
    void disconnect();
    
    /**
     * Проверить, подключен ли кард ридер
     * @return true если подключен
     */
    boolean isConnected();
    
    /**
     * Отправить APDU команду
     * @param command APDU команда
     * @return ответ от карты
     */
    byte[] sendCommand(byte[] command);
}
