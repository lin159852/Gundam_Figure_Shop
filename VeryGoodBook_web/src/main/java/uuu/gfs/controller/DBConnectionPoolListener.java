package uuu.gfs.controller;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import uuu.gfs.service.RDBConnection;

/**
 * 網站關閉(或在Eclipse重新部署)時關閉資料庫連線池
 * 沒有關閉的話，舊的連線與連線池的背景執行緒會一直留著，重新部署幾次後Tomcat會出現memory leak警告
 */
@WebListener //Tomcat啟動網站時會自動註冊這個監聽器，不需要寫在web.xml
public class DBConnectionPoolListener implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		//網站啟動時不需要做事: 連線池在第一次查詢資料庫時才會建立連線
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		RDBConnection.closePool(); //網站關閉時: 關閉連線池裡的所有連線與背景執行緒
	}

}
