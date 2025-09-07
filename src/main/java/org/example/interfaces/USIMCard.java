package org.example.interfaces;

public interface USIMCard {
    
    /**
     * Выбрать DFtelecom
     * @return true если выбор успешен
     */
    boolean selectDFTelecom();
    
    /**
     * Прочитать файл EFsume
     * @return содержимое файла EFsume
     */
    byte[] readEFsume();
    
    /**
     * Проверить, доступна ли USIM карта
     * @return true если карта доступна
     */
    boolean isCardPresent();
    
    /**
     * Получить ATR (Answer To Reset) карты
     * @return ATR карты
     */
    byte[] getATR();
}
