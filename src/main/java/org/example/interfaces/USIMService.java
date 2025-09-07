package org.example.interfaces;

/**
 * Основной сервис для работы с USIM картами
 */
public interface USIMService {
    
    /**
     * Инициализировать сервис
     * @return true если инициализация успешна
     */
    boolean initialize();
    
    /**
     * Прочитать EFsume с подключенной карты
     * @return содержимое файла EFsume
     */
    String readEFsume();
    
    /**
     * Получить список доступных кард ридеров
     * @return список имен кард ридеров
     */
    java.util.List<String> getAvailableReaders();
    
    /**
     * Подключиться к указанному кард ридеру
     * @param readerName имя кард ридера
     * @return true если подключение успешно
     */
    boolean connectToReader(String readerName);
    
    /**
     * Отключиться от кард ридера
     */
    void disconnect();
    
    /**
     * Проверить, подключен ли сервис
     * @return true если подключен
     */
    boolean isConnected();
}
