package shared;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TCKimlikValidatorTest {

    @Test
    public void testIsTcKimlikGecerli_HappyPath() {
        // Gerçek ve matematiksel olarak geçerli bir TCKN örneği
        assertTrue(TCKimlikValidator.isTcKimlikGecerli("11111111110"), "Geçerli bir TCKN için true dönmelidir.");
    }

    @Test
    public void testIsTcKimlikGecerli_InvalidLength() {
        assertFalse(TCKimlikValidator.isTcKimlikGecerli("1111111111"), "10 haneli TCKN için false dönmelidir.");
        assertFalse(TCKimlikValidator.isTcKimlikGecerli("111111111101"), "12 haneli TCKN için false dönmelidir.");
    }

    @Test
    public void testIsTcKimlikGecerli_StartsWithZero() {
        assertFalse(TCKimlikValidator.isTcKimlikGecerli("01111111110"), "0 ile başlayan TCKN için false dönmelidir.");
    }

    @Test
    public void testIsTcKimlikGecerli_ContainsNonNumeric() {
        assertFalse(TCKimlikValidator.isTcKimlikGecerli("11111A11110"), "Harf içeren TCKN için false dönmelidir.");
        assertFalse(TCKimlikValidator.isTcKimlikGecerli("11111-11110"), "Özel karakter içeren TCKN için false dönmelidir.");
    }

    @Test
    public void testIsTcKimlikGecerli_FailsChecksum() {
        // 11 haneli, 0 ile başlamıyor, sadece rakam ama algoritmayı sağlamıyor
        assertFalse(TCKimlikValidator.isTcKimlikGecerli("12345678901"), "Algoritmayı sağlamayan TCKN için false dönmelidir.");
    }
}
