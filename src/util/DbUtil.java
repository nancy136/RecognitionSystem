package util;

import java.sql.Connection;
import java.sql.DriverManager;

//与数据库建立连接
public class DbUtil {
	private static String jdbcDriver="com.mysql.cj.jdbc.Driver";
	private static ReadProperties rp=ReadProperties.initial();
	public static Connection getConnection() {
		try {
			//加载数据库驱动
			Class.forName(jdbcDriver);
			//获取数据库连接
			Connection connection=DriverManager.getConnection(rp.dbUtil,rp.dbUserName,rp.dbPassword);
			return connection;
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		}
		return null;
	}
}