package shared;

/**
 * TC Kimlik Numarası (TCKN) doğrulama işlemlerini yapan yardımcı sınıf.
 */
public class TCKimlikValidator {

    /**
     * Verilen TCKN'nin matematiksel olarak geçerli olup olmadığını kontrol eder.
     * 
     * Kurallar:
     * 1. 11 haneli olmalıdır.
     * 2. Sadece rakamlardan oluşmalıdır.
     * 3. İlk hanesi 0 olamaz.
     * 4. 1. 3. 5. 7. ve 9. hanelerin toplamının 7 katından, 2. 4. 6. ve 8. hanelerin toplamı çıkartıldığında,
     *    elde edilen sonucun 10'a bölümünden kalan 10. haneyi vermelidir.
     * 5. İlk 10 hanenin toplamının 10'a bölümünden kalan 11. haneyi vermelidir.
     *
     * @param tcKimlik Doğrulanacak TCKN metni
     * @return TCKN geçerliyse true, değilse false
     */
    public static boolean isTcKimlikGecerli(String tcKimlik) {
        if (tcKimlik == null) {
            return false;
        }

        // 1. Uzunluk 11 olmalı
        if (tcKimlik.length() != 11) {
            return false;
        }

        // 2. Sadece rakamlardan oluşmalı
        if (!tcKimlik.matches("\\d+")) {
            return false;
        }

        // 3. İlk rakam 0 olamaz
        if (tcKimlik.startsWith("0")) {
            return false;
        }

        int[] digits = new int[11];
        for (int i = 0; i < 11; i++) {
            digits[i] = tcKimlik.charAt(i) - '0'; // Char to int
        }

        // 4. 10. hane kontrolü
        int sumOdd = digits[0] + digits[2] + digits[4] + digits[6] + digits[8];
        int sumEven = digits[1] + digits[3] + digits[5] + digits[7];
        int digit10 = (sumOdd * 7 - sumEven) % 10;
        if (digit10 < 0) {
            digit10 += 10; // Negatif modulo ihtimaline karşı
        }

        if (digits[9] != digit10) {
            return false;
        }

        // 5. 11. hane kontrolü
        int sumFirst10 = 0;
        for (int i = 0; i < 10; i++) {
            sumFirst10 += digits[i];
        }
        int digit11 = sumFirst10 % 10;

        if (digits[10] != digit11) {
            return false;
        }

        return true;
    }
}
