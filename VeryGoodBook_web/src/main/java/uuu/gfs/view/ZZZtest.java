package uuu.gfs.view;

import java.nio.file.Paths;

public class ZZZtest {

	public static void main(String[] args) {
        // 取得目前工作目錄
		String currentDirectory = System.getProperty("user.dir");
        
        // 組合 src\main\webapp\images 資料夾路徑
		String imagesPath = Paths.get(currentDirectory, "src", "main", "webapp", "images").toString();
        
        // 輸出 images 資料夾路徑
        System.out.println("Images directory: " + imagesPath);
    }

}
