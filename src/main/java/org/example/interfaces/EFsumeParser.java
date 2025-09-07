package org.example.interfaces;

public interface EFsumeParser {
    
    /**
     * Парсить содержимое файла EFsume
     * @param efsumeData сырые данные файла EFsume
     * @return отформатированное содержимое
     */
    String parse(byte[] efsumeData);
    
    /**
     * Проверить валидность данных EFsume
     * @param efsumeData сырые данные файла EFsume
     * @return true если данные валидны
     */
    boolean isValid(byte[] efsumeData);
}
