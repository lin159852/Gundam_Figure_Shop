package uuu.gfs.test;

import java.util.ArrayList;

public class TestShiftOperator {

	public static void main(String[] args) {
//		int a = 15;
//		int b = 16;
//		System.out.printf("ab:%s\n",a|b);
//		int c = 15;
//		int d = 30;
//		System.out.printf("cd:%s\n",c|d);
//		int e = 15;
//		int f = 16;
//		System.out.printf("ef:%s\n",e^f);
		
//		int i = -8;
//		int j = 2;
//		System.out.println(i>>j);
//		System.out.println(i>>>j);
//		System.out.println(i<<j);
		
		String binaryString = "0100";
        int binaryValue = Integer.parseInt(binaryString, 2);
        System.out.println(binaryValue);  // 會輸出 4
        
        int number = 4;
        int num = number<<(3-1);
        System.out.println(num);
        String binString = String.format("%6s", Integer.toBinaryString(num)).replace(' ', '0');
        System.out.println(binString);  // 會輸出 "010000"
        
        char[] charArray = binString.toCharArray();
        // 輸出每個字元
        for (char c : charArray) {
            System.out.println(c);
            System.out.println(num++);
        }
        // 輸出每個字元
        for (int i = 0; i < binString.length(); i++) {
            char c = binString.charAt(i);
            System.out.println(c);
        }
	}

}
