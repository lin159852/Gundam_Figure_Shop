package uuu.gfs.test;

import java.math.BigInteger;
import java.security.SecureRandom;

public class SimpleRSA {

    private BigInteger n, d, e;

    private int bitlen = 1024;

    public SimpleRSA() {
        SecureRandom r = new SecureRandom();
        BigInteger p = BigInteger.probablePrime(bitlen / 2, r);
        BigInteger q = BigInteger.probablePrime(bitlen / 2, r);
        n = p.multiply(q);
        
        BigInteger phi = (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));
        
        e = BigInteger.valueOf(65537); // 常用的公開指數
        d = e.modInverse(phi);
    }

    public byte[] encrypt(byte[] message) {
        return (new BigInteger(message)).modPow(e, n).toByteArray();
    }

    public byte[] decrypt(byte[] encrypted) {
        return (new BigInteger(encrypted)).modPow(d, n).toByteArray();
    }

    public static void main(String[] args) {
        SimpleRSA rsa = new SimpleRSA();

        String text = "Hello RSA";
        System.out.println("原始訊息: " + text);

        byte[] encrypted = rsa.encrypt(text.getBytes());
        System.out.println("加密訊息: " + new String(encrypted));

        byte[] decrypted = rsa.decrypt(encrypted);
        System.out.println("解密訊息: " + new String(decrypted));
    }
}
